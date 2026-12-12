<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Repayment Counter | AurumVault" />
<c:set var="pageHeading" value="Loan Repayment & Settlement Counter" />
<c:set var="pageSubheading" value="Search loan account, collect partial or full repayments, and issue instant receipts" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<c:if test="${not empty newReceiptId}">
    <div class="alert alert-warning d-flex justify-content-between align-items-center mb-4 no-print">
        <div><i class="bi bi-printer-fill me-2"></i>Payment receipt is ready for printing.</div>
        <a href="${pageContext.request.contextPath}/repayments?action=receipt&id=${newReceiptId}" class="btn btn-sm btn-navy">
            Print Transaction Receipt
        </a>
    </div>
</c:if>

<!-- Loan Search Card -->
<div class="bank-card p-4 mb-4">
    <h6 class="fw-bold mb-3"><i class="bi bi-search text-warning me-2"></i>Step 1: Find Loan Account</h6>
    <form action="${pageContext.request.contextPath}/repayments" method="get" class="row g-3 align-items-end">
        <div class="col-md-5">
            <label for="loanQuery" class="form-label small fw-semibold text-muted">Search by Loan Number or Loan ID</label>
            <input type="text" class="form-control" id="loanQuery" name="loanQuery"
                   value="<c:out value='${loanQuery}' />" placeholder="e.g., GL-2026-0001 or 1" required>
        </div>
        <div class="col-md-5">
            <label for="activeLoanQuickSelect" class="form-label small fw-semibold text-muted">Or Pick an Active Loan</label>
            <select class="form-select" id="activeLoanQuickSelect" onchange="if(this.value){document.getElementById('loanQuery').value=this.value;}">
                <option value="">-- Select Active Loan --</option>
                <c:forEach var="al" items="${activeLoans}">
                    <option value="${al.loanNumber}" ${loanQuery == al.loanNumber ? 'selected' : ''}>
                        <c:out value="${al.loanNumber} - ${al.customerName} (Bal: ₹${al.outstandingBalance})" />
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <button type="submit" class="btn btn-navy w-100">Load Loan</button>
        </div>
    </form>
    <c:if test="${not empty lookupError}">
        <div class="alert alert-warning mt-3 mb-0 small"><c:out value="${lookupError}" /></div>
    </c:if>
</div>

<!-- Selected Loan Payment Workspace -->
<c:if test="${selectedLoan != null}">
    <div class="row g-4 mb-4">
        <div class="col-lg-6">
            <div class="bank-card p-4 h-100">
                <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-3">
                    <div>
                        <h5 class="fw-bold mb-0"><c:out value="${selectedLoan.loanNumber}" /></h5>
                        <small class="text-muted">Customer: <c:out value="${selectedLoan.customerName}" /> (<c:out value="${selectedLoan.customerCode}" />)</small>
                    </div>
                    <span class="badge-status status-${selectedLoan.status}"><c:out value="${selectedLoan.status}" /></span>
                </div>

                <div class="row g-3">
                    <div class="col-sm-4">
                        <div class="p-3 bg-light rounded-3 border">
                            <div class="small text-muted">Total Payable</div>
                            <div class="fw-bold"><fmt:formatNumber value="${selectedLoan.totalPayable}" type="currency" currencySymbol="₹" /></div>
                        </div>
                    </div>
                    <div class="col-sm-4">
                        <div class="p-3 bg-light rounded-3 border">
                            <div class="small text-muted">Already Paid</div>
                            <div class="fw-bold text-success"><fmt:formatNumber value="${selectedLoan.amountPaid}" type="currency" currencySymbol="₹" /></div>
                        </div>
                    </div>
                    <div class="col-sm-4">
                        <div class="p-3 rounded-3 border" style="background: #fff8e6;">
                            <div class="small text-muted">Outstanding</div>
                            <div class="fw-bold text-danger"><fmt:formatNumber value="${selectedLoan.outstandingBalance}" type="currency" currencySymbol="₹" /></div>
                        </div>
                    </div>
                </div>

                <div class="mt-3 small text-muted">
                    Principal: <strong><fmt:formatNumber value="${selectedLoan.principalAmount}" type="currency" currencySymbol="₹" /></strong> ·
                    Interest: <strong><fmt:formatNumber value="${selectedLoan.interestAmount}" type="currency" currencySymbol="₹" /></strong>
                    (<c:out value="${selectedLoan.interestRate}" />% for <c:out value="${selectedLoan.durationMonths}" />m)
                </div>
            </div>
        </div>

        <div class="col-lg-6">
            <div class="bank-card p-4 h-100">
                <h6 class="fw-bold mb-3"><i class="bi bi-cash-coin text-warning me-2"></i>Step 2: Record Repayment</h6>
                <c:choose>
                    <c:when test="${selectedLoan.status == 'ACTIVE' && selectedLoan.outstandingBalance.signum() > 0}">
                        <form action="${pageContext.request.contextPath}/repayments" method="post" class="needs-validation show-loader" novalidate>
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="repaymentNonce" value="${repaymentNonce}">
                            <input type="hidden" name="loanId" value="${selectedLoan.loanId}">
                            <input type="hidden" name="loanQuery" value="<c:out value='${selectedLoan.loanNumber}' />">

                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label for="amountPaid" class="form-label fw-semibold">Payment Amount (₹) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="number" step="0.01" min="0.01" max="${selectedLoan.outstandingBalance}"
                                               class="form-control" id="amountPaid" name="amountPaid" required>
                                        <button type="button" class="btn btn-outline-secondary btn-sm"
                                                onclick="document.getElementById('amountPaid').value='${selectedLoan.outstandingBalance}';">
                                            Full
                                        </button>
                                    </div>
                                    <div class="form-text">Max payable: ₹<c:out value="${selectedLoan.outstandingBalance}" /></div>
                                </div>

                                <div class="col-md-6">
                                    <label for="paymentMode" class="form-label fw-semibold">Payment Mode <span class="text-danger">*</span></label>
                                    <select class="form-select" id="paymentMode" name="paymentMode" required>
                                        <option value="CASH">Cash</option>
                                        <option value="UPI">UPI</option>
                                        <option value="BANK_TRANSFER">Bank Transfer (NEFT/IMPS)</option>
                                        <option value="CARD">Debit/Credit Card</option>
                                        <option value="CHEQUE">Cheque</option>
                                    </select>
                                </div>

                                <div class="col-12">
                                    <label for="referenceNote" class="form-label fw-semibold">Transaction Reference / Note</label>
                                    <input type="text" class="form-control" id="referenceNote" name="referenceNote"
                                           maxlength="200" placeholder="UTR number, receipt memo, or counter remark...">
                                </div>
                            </div>

                            <div class="mt-3 text-end">
                                <button type="submit" class="btn btn-gold px-4">
                                    <i class="bi bi-check2-circle me-1"></i> Post Repayment
                                </button>
                            </div>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-secondary mb-0">
                            <i class="bi bi-info-circle me-1"></i>
                            Repayments are disabled because this loan status is <strong><c:out value="${selectedLoan.status}" /></strong>
                            (Outstanding: <fmt:formatNumber value="${selectedLoan.outstandingBalance}" type="currency" currencySymbol="₹" />).
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</c:if>

<!-- Repayment History Table -->
<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom bg-white d-flex flex-wrap gap-2 justify-content-between align-items-center">
        <h6 class="fw-bold mb-0"><i class="bi bi-receipt-cutoff text-warning me-2"></i>Repayment Ledger (${repayments.size()})</h6>
        <form action="${pageContext.request.contextPath}/repayments" method="get" class="d-flex flex-wrap gap-2">
            <input type="text" name="search" class="form-control form-control-sm" style="width: 210px;"
                   value="<c:out value='${searchQuery}' />" placeholder="Txn ID, Loan #, Customer...">
            <input type="date" name="fromDate" class="form-control form-control-sm" value="<c:out value='${fromDate}' />">
            <input type="date" name="toDate" class="form-control form-control-sm" value="<c:out value='${toDate}' />">
            <button type="submit" class="btn btn-sm btn-navy">Filter</button>
            <a href="${pageContext.request.contextPath}/repayments" class="btn btn-sm btn-outline-secondary">Reset</a>
        </form>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>Transaction ID</th>
                    <th>Loan #</th>
                    <th>Customer</th>
                    <th>Mode</th>
                    <th>Paid</th>
                    <th>Balance Before</th>
                    <th>Balance After</th>
                    <th>Date &amp; Time</th>
                    <th class="text-end">Receipt</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty repayments}">
                        <tr><td colspan="9" class="text-center text-muted py-4">No repayment transactions found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${repayments}">
                            <tr>
                                <td class="fw-bold"><c:out value="${r.transactionId}" /></td>
                                <td><a href="${pageContext.request.contextPath}/loans?action=view&id=${r.loanId}" class="fw-semibold text-decoration-none"><c:out value="${r.loanNumber}" /></a></td>
                                <td>
                                    <div><c:out value="${r.customerName}" /></div>
                                    <small class="text-muted"><c:out value="${r.customerCode}" /></small>
                                </td>
                                <td><span class="badge bg-light text-dark border"><c:out value="${r.paymentMode}" /></span></td>
                                <td class="fw-bold text-success"><fmt:formatNumber value="${r.amountPaid}" type="currency" currencySymbol="₹" /></td>
                                <td><fmt:formatNumber value="${r.balanceBefore}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-semibold"><fmt:formatNumber value="${r.balanceAfter}" type="currency" currencySymbol="₹" /></td>
                                <td class="small text-muted"><c:out value="${r.paymentDate}" /></td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/repayments?action=receipt&id=${r.repaymentId}" class="btn btn-sm btn-outline-dark">
                                        <i class="bi bi-printer"></i> Print
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
