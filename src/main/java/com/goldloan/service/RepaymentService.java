package com.goldloan.service;

import com.goldloan.dao.GoldDAO;
import com.goldloan.dao.LoanDAO;
import com.goldloan.dao.RepaymentDAO;
import com.goldloan.model.GoldDetail;
import com.goldloan.model.Loan;
import com.goldloan.model.Repayment;
import com.goldloan.util.DBConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Transactional repayment processor ensuring atomic balance updates,
 * overpayment prevention, and automatic loan closure.
 */
public class RepaymentService {

    private static final Set<String> ALLOWED_MODES = Set.of("CASH", "UPI", "BANK_TRANSFER", "CHEQUE", "CARD");

    private final LoanDAO loanDAO = new LoanDAO();
    private final RepaymentDAO repaymentDAO = new RepaymentDAO();
    private final GoldDAO goldDAO = new GoldDAO();

    public Repayment recordRepayment(int loanId, BigDecimal amountPaid, String paymentMode,
                                     String referenceNote, int adminId) throws SQLException {
        if (amountPaid == null || amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Repayment amount must be greater than zero.");
        }
        BigDecimal normalizedAmount = amountPaid.setScale(2, RoundingMode.HALF_UP);
        String mode = paymentMode == null ? "CASH" : paymentMode.trim().toUpperCase();
        if (!ALLOWED_MODES.contains(mode)) {
            throw new IllegalArgumentException("Unsupported payment mode: " + mode);
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                // Row-level lock on the loan prevents concurrent overpayment or double-processing
                Loan loan = loanDAO.findById(conn, loanId, true);
                if (loan == null) {
                    throw new IllegalArgumentException("Loan account not found.");
                }
                if (!"ACTIVE".equalsIgnoreCase(loan.getStatus())) {
                    throw new IllegalArgumentException("Repayments can only be recorded for ACTIVE loans (current status: " + loan.getStatus() + ").");
                }
                BigDecimal balanceBefore = loan.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP);
                if (balanceBefore.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("This loan already has a zero outstanding balance.");
                }
                if (normalizedAmount.compareTo(balanceBefore) > 0) {
                    throw new IllegalArgumentException(
                        String.format("Repayment amount (₹%s) exceeds outstanding balance (₹%s).",
                            normalizedAmount.toPlainString(), balanceBefore.toPlainString())
                    );
                }

                BigDecimal balanceAfter = balanceBefore.subtract(normalizedAmount).setScale(2, RoundingMode.HALF_UP);
                BigDecimal newTotalPaid = loan.getAmountPaid().add(normalizedAmount).setScale(2, RoundingMode.HALF_UP);

                String newStatus = loan.getStatus();
                Date closedDate = loan.getClosedDate();
                if (balanceAfter.compareTo(BigDecimal.ZERO) == 0) {
                    newStatus = "CLOSED";
                    closedDate = Date.valueOf(LocalDate.now());
                }

                Repayment repayment = new Repayment();
                repayment.setTransactionId(repaymentDAO.generateNextTransactionId(conn));
                repayment.setLoanId(loan.getLoanId());
                repayment.setLoanNumber(loan.getLoanNumber());
                repayment.setCustomerId(loan.getCustomerId());
                repayment.setCustomerName(loan.getCustomerName());
                repayment.setCustomerCode(loan.getCustomerCode());
                repayment.setRecordedByAdminId(adminId);
                repayment.setAmountPaid(normalizedAmount);
                repayment.setBalanceBefore(balanceBefore);
                repayment.setBalanceAfter(balanceAfter);
                repayment.setPaymentMode(mode);
                repayment.setReferenceNote(referenceNote);

                repaymentDAO.insert(conn, repayment);
                loanDAO.updateRepaymentBalances(conn, loanId, newTotalPaid, balanceAfter, newStatus, closedDate);

                // Release pledged gold items automatically upon full repayment
                if ("CLOSED".equals(newStatus)) {
                    List<GoldDetail> items = goldDAO.findByLoanId(conn, loanId);
                    for (GoldDetail item : items) {
                        goldDAO.updateStatus(conn, item.getGoldId(), "RELEASED");
                    }
                }

                conn.commit();
                return repayment;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqle) throw sqle;
                if (e instanceof IllegalArgumentException iae) throw iae;
                throw new IllegalStateException("Failed to record repayment", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
