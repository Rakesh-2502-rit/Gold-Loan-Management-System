package com.goldloan.service;

import com.goldloan.dao.CustomerDAO;
import com.goldloan.dao.GoldDAO;
import com.goldloan.dao.LoanDAO;
import com.goldloan.model.Customer;
import com.goldloan.model.GoldDetail;
import com.goldloan.model.Loan;
import com.goldloan.util.AppConfig;
import com.goldloan.util.DBConnection;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Business logic and transactional orchestration for Gold Loan processing.
 */
public class LoanService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE = new BigDecimal("12");

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final GoldDAO goldDAO = new GoldDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    public BigDecimal calculateEligibleAmount(BigDecimal totalGoldValue, BigDecimal ltvPercentage) {
        if (totalGoldValue == null || totalGoldValue.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return totalGoldValue.multiply(ltvPercentage)
            .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    /**
     * Simple Interest = (Principal * AnnualRate * (DurationMonths / 12)) / 100
     */
    public BigDecimal calculateSimpleInterest(BigDecimal principal, BigDecimal annualRate, int durationMonths) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Principal amount must be greater than zero.");
        }
        if (annualRate == null || annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        if (durationMonths <= 0 || durationMonths > 120) {
            throw new IllegalArgumentException("Loan duration must be between 1 and 120 months.");
        }
        BigDecimal timeInYears = BigDecimal.valueOf(durationMonths).divide(TWELVE, MathContext.DECIMAL128);
        return principal.multiply(annualRate)
            .multiply(timeInYears)
            .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    public Loan createLoanApplication(int customerId, List<Integer> goldIds, BigDecimal principalAmount,
                                      BigDecimal interestRate, int durationMonths, String remarks) throws SQLException {
        if (goldIds == null || goldIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one available pledged gold item.");
        }
        if (principalAmount == null || principalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Requested loan principal must be greater than zero.");
        }
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0 || interestRate.compareTo(new BigDecimal("60")) > 0) {
            throw new IllegalArgumentException("Annual interest rate must be between 0% and 60%.");
        }
        if (durationMonths <= 0 || durationMonths > 60) {
            throw new IllegalArgumentException("Loan duration must be between 1 and 60 months.");
        }

        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Selected customer does not exist.");
        }

        Set<Integer> uniqueGoldIds = new LinkedHashSet<>(goldIds);
        BigDecimal ltv = AppConfig.getDefaultLtvPercentage();

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<GoldDetail> selectedGold = new ArrayList<>();
                BigDecimal totalGoldValue = BigDecimal.ZERO;

                for (Integer gid : uniqueGoldIds) {
                    GoldDetail gold = goldDAO.findByIdForUpdate(conn, gid);
                    if (gold == null) {
                        throw new IllegalArgumentException("Gold item ID " + gid + " was not found.");
                    }
                    if (gold.getCustomerId() != customerId) {
                        throw new IllegalArgumentException("Gold item " + gold.getGoldCode() + " does not belong to the selected customer.");
                    }
                    if (!"AVAILABLE".equalsIgnoreCase(gold.getStatus())) {
                        throw new IllegalArgumentException("Gold item " + gold.getGoldCode() + " is not available for pledging (status: " + gold.getStatus() + ").");
                    }
                    selectedGold.add(gold);
                    totalGoldValue = totalGoldValue.add(gold.getEstimatedValue());
                }

                BigDecimal eligibleAmount = calculateEligibleAmount(totalGoldValue, ltv);
                if (principalAmount.compareTo(eligibleAmount) > 0) {
                    throw new IllegalArgumentException(
                        String.format("Requested amount (₹%s) exceeds eligible LTV limit (₹%s at %s%% LTV).",
                            principalAmount.toPlainString(), eligibleAmount.toPlainString(), ltv.toPlainString())
                    );
                }

                BigDecimal interestAmount = calculateSimpleInterest(principalAmount, interestRate, durationMonths);
                BigDecimal totalPayable = principalAmount.add(interestAmount).setScale(2, RoundingMode.HALF_UP);

                Loan loan = new Loan();
                loan.setLoanNumber(loanDAO.generateNextLoanNumber(conn));
                loan.setCustomerId(customerId);
                loan.setTotalGoldValue(totalGoldValue.setScale(2, RoundingMode.HALF_UP));
                loan.setLtvPercentage(ltv);
                loan.setEligibleAmount(eligibleAmount);
                loan.setPrincipalAmount(principalAmount.setScale(2, RoundingMode.HALF_UP));
                loan.setInterestRate(interestRate.setScale(2, RoundingMode.HALF_UP));
                loan.setDurationMonths(durationMonths);
                loan.setInterestAmount(interestAmount);
                loan.setTotalPayable(totalPayable);
                loan.setAmountPaid(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                loan.setOutstandingBalance(totalPayable);
                loan.setStatus("PENDING");
                loan.setApplicationDate(Date.valueOf(LocalDate.now()));
                loan.setRemarks(remarks);

                int loanId = loanDAO.insertLoan(conn, loan);
                loanDAO.insertLoanGoldItems(conn, loanId, selectedGold);
                for (GoldDetail g : selectedGold) {
                    goldDAO.updateStatus(conn, g.getGoldId(), "PLEDGED");
                }

                conn.commit();
                loan.setGoldItems(selectedGold);
                return loan;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqle) {
                    throw sqle;
                }
                if (e instanceof IllegalArgumentException iae) {
                    throw iae;
                }
                throw new IllegalStateException("Failed to create loan application", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void approveLoan(int loanId, int adminId, boolean activateImmediately, String remarks) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Loan loan = loanDAO.findById(conn, loanId, true);
                if (loan == null) {
                    throw new IllegalArgumentException("Loan not found.");
                }
                if (!"PENDING".equalsIgnoreCase(loan.getStatus())) {
                    throw new IllegalArgumentException("Only PENDING loans can be approved (current status: " + loan.getStatus() + ").");
                }
                // Re-verify business rule: Principal must not exceed eligible LTV amount
                BigDecimal recalculatedEligible = calculateEligibleAmount(loan.getTotalGoldValue(), loan.getLtvPercentage());
                if (loan.getPrincipalAmount().compareTo(recalculatedEligible) > 0) {
                    throw new IllegalArgumentException("Cannot approve loan: Principal exceeds eligible LTV limit.");
                }

                LocalDate today = LocalDate.now();
                Date approvalDate = Date.valueOf(today);
                String targetStatus = activateImmediately ? "ACTIVE" : "APPROVED";
                Date disbursementDate = activateImmediately ? Date.valueOf(today) : null;
                Date dueDate = activateImmediately ? Date.valueOf(today.plusMonths(loan.getDurationMonths())) : null;
                String finalRemarks = (remarks != null && !remarks.isBlank()) ? remarks.trim() : loan.getRemarks();

                loanDAO.updateApprovalStatus(conn, loanId, adminId, targetStatus, approvalDate, disbursementDate, dueDate, finalRemarks);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqle) throw sqle;
                if (e instanceof IllegalArgumentException iae) throw iae;
                throw new IllegalStateException("Failed to approve loan", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void disburseApprovedLoan(int loanId, int adminId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Loan loan = loanDAO.findById(conn, loanId, true);
                if (loan == null) {
                    throw new IllegalArgumentException("Loan not found.");
                }
                if (!"APPROVED".equalsIgnoreCase(loan.getStatus())) {
                    throw new IllegalArgumentException("Only APPROVED loans can be disbursed (current status: " + loan.getStatus() + ").");
                }
                LocalDate today = LocalDate.now();
                Date approvalDate = loan.getApprovalDate() != null ? loan.getApprovalDate() : Date.valueOf(today);
                Date disbursementDate = Date.valueOf(today);
                Date dueDate = Date.valueOf(today.plusMonths(loan.getDurationMonths()));

                loanDAO.updateApprovalStatus(conn, loanId, adminId, "ACTIVE", approvalDate, disbursementDate, dueDate, loan.getRemarks());
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqle) throw sqle;
                if (e instanceof IllegalArgumentException iae) throw iae;
                throw new IllegalStateException("Failed to disburse loan", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void rejectLoan(int loanId, int adminId, String remarks) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Loan loan = loanDAO.findById(conn, loanId, true);
                if (loan == null) {
                    throw new IllegalArgumentException("Loan not found.");
                }
                if (!"PENDING".equalsIgnoreCase(loan.getStatus()) && !"APPROVED".equalsIgnoreCase(loan.getStatus())) {
                    throw new IllegalArgumentException("Only PENDING or APPROVED loans can be rejected.");
                }
                String finalRemarks = (remarks != null && !remarks.isBlank()) ? remarks.trim() : "Application rejected by administrator";
                loanDAO.updateApprovalStatus(conn, loanId, adminId, "REJECTED", Date.valueOf(LocalDate.now()), null, null, finalRemarks);

                List<GoldDetail> items = goldDAO.findByLoanId(conn, loanId);
                for (GoldDetail item : items) {
                    goldDAO.updateStatus(conn, item.getGoldId(), "AVAILABLE");
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqle) throw sqle;
                if (e instanceof IllegalArgumentException iae) throw iae;
                throw new IllegalStateException("Failed to reject loan", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
