<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Payment Receipt ${repayment.transactionId} | AurumVault" />
<c:set var="pageHeading" value="Official Repayment Receipt" />
<c:set var="pageSubheading" value="Transaction ${repayment.transactionId}" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3 no-print">
    <a href="${pageContext.request.contextPath}/repayments?loanQuery=${repayment.loanNumber}" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to Repayments
    </a>
    <button type="button" onclick="window.print()" class="btn btn-navy">
        <i class="bi bi-printer-fill me-1"></i> Print Payment Receipt
    </button>
</div>

<div class="bank-card p-4 p-md-5 mx-auto" style="max-width: 720px;">
    <div class="d-flex justify-content-between align-items-start border-bottom pb-4 mb-4">
        <div class="d-flex align-items-center gap-3">
            <img src="${pageContext.request.contextPath}/images/vault-crest.svg" alt="AurumVault" width="48" height="48">
            <div>
                <h4 class="fw-bold mb-0">AurumVault Gold Finance</h4>
                <small class="text-muted">Official Loan Repayment Voucher</small>
            </div>
        </div>
        <div class="text-end">
            <div class="fw-bold text-dark"><c:out value="${repayment.transactionId}" /></div>
            <div class="small text-muted"><c:out value="${repayment.paymentDate}" /></div>
        </div>
    </div>

    <div class="row g-3 mb-4 small">
        <div class="col-6">
            <div class="text-muted">Customer Name</div>
            <div class="fw-bold fs-6"><c:out value="${repayment.customerName}" /></div>
            <div class="text-muted"><c:out value="${repayment.customerCode}" /> · <c:out value="${repayment.customerPhone}" /></div>
        </div>
        <div class="col-6 text-end">
            <div class="text-muted">Loan Account Number</div>
            <div class="fw-bold fs-6"><c:out value="${repayment.loanNumber}" /></div>
            <span class="badge-status status-${loan.status}"><c:out value="${loan.status}" /></span>
        </div>
    </div>

    <table class="table table-bordered mb-4">
        <tbody>
            <tr>
                <th class="bg-light w-50">Payment Mode</th>
                <td><c:out value="${repayment.paymentMode}" /></td>
            </tr>
            <tr>
                <th class="bg-light">Previous Outstanding Balance</th>
                <td><fmt:formatNumber value="${repayment.balanceBefore}" type="currency" currencySymbol="₹" /></td>
            </tr>
            <tr>
                <th class="bg-light">Amount Paid Now</th>
                <td class="fw-bold fs-5 text-success"><fmt:formatNumber value="${repayment.amountPaid}" type="currency" currencySymbol="₹" /></td>
            </tr>
            <tr>
                <th class="bg-light">Remaining Outstanding Balance</th>
                <td class="fw-bold"><fmt:formatNumber value="${repayment.balanceAfter}" type="currency" currencySymbol="₹" /></td>
            </tr>
            <c:if test="${not empty repayment.referenceNote}">
                <tr>
                    <th class="bg-light">Reference / Note</th>
                    <td><c:out value="${repayment.referenceNote}" /></td>
                </tr>
            </c:if>
        </tbody>
    </table>

    <c:if test="${repayment.balanceAfter.signum() == 0}">
        <div class="alert alert-success text-center fw-semibold mb-4">
            <i class="bi bi-patch-check-fill me-1"></i> Loan Fully Settled — Account CLOSED &amp; Pledged Gold Authorized for Release.
        </div>
    </c:if>

    <div class="d-flex justify-content-between pt-4 border-top small text-muted">
        <div>Processed By: <strong><c:out value="${repayment.recordedByName != null ? repayment.recordedByName : sessionScope.loggedInAdmin.fullName}" /></strong></div>
        <div>Authorized Cashier Signature: ___________________</div>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
