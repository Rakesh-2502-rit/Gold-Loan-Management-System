<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Loan Receipt ${loan.loanNumber} | AurumVault" />
<c:set var="pageHeading" value="Loan Sanction & Pledge Receipt" />
<c:set var="pageSubheading" value="Official branch receipt for ${loan.loanNumber}" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3 no-print">
    <a href="${pageContext.request.contextPath}/loans?action=view&id=${loan.loanId}" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to Loan Details
    </a>
    <button type="button" onclick="window.print()" class="btn btn-navy">
        <i class="bi bi-printer-fill me-1"></i> Print Loan Receipt
    </button>
</div>

<div class="bank-card p-4 p-md-5 mx-auto" style="max-width: 860px;">
    <div class="d-flex justify-content-between align-items-start border-bottom pb-4 mb-4">
        <div class="d-flex align-items-center gap-3">
            <img src="${pageContext.request.contextPath}/images/vault-crest.svg" alt="AurumVault" width="52" height="52">
            <div>
                <h4 class="fw-bold mb-0">AurumVault Gold Finance</h4>
                <small class="text-muted">Official Gold Loan Sanction &amp; Collateral Receipt</small>
            </div>
        </div>
        <div class="text-end">
            <div class="fw-bold fs-5 text-dark"><c:out value="${loan.loanNumber}" /></div>
            <span class="badge-status status-${loan.status}"><c:out value="${loan.status}" /></span>
            <div class="small text-muted mt-1">Date: <c:out value="${loan.applicationDate}" /></div>
        </div>
    </div>

    <div class="row g-4 mb-4">
        <div class="col-md-6">
            <h6 class="text-uppercase small fw-bold text-muted mb-2">Borrower Details</h6>
            <div class="fw-bold"><c:out value="${loan.customerName}" /></div>
            <div class="small text-muted">Customer Code: <c:out value="${loan.customerCode}" /></div>
            <div class="small text-muted">Phone: <c:out value="${loan.customerPhone}" /></div>
            <div class="small text-muted"><c:out value="${loan.customerAddress}" /></div>
        </div>
        <div class="col-md-6">
            <h6 class="text-uppercase small fw-bold text-muted mb-2">Loan Terms &amp; Interest</h6>
            <div class="d-flex justify-content-between small mb-1">
                <span>Principal Amount:</span>
                <strong><fmt:formatNumber value="${loan.principalAmount}" type="currency" currencySymbol="₹" /></strong>
            </div>
            <div class="d-flex justify-content-between small mb-1">
                <span>Annual Interest Rate:</span>
                <strong><c:out value="${loan.interestRate}" />% p.a.</strong>
            </div>
            <div class="d-flex justify-content-between small mb-1">
                <span>Tenure:</span>
                <strong><c:out value="${loan.durationMonths}" /> Months</strong>
            </div>
            <div class="d-flex justify-content-between small mb-1">
                <span>Simple Interest:</span>
                <strong><fmt:formatNumber value="${loan.interestAmount}" type="currency" currencySymbol="₹" /></strong>
            </div>
            <div class="d-flex justify-content-between border-top pt-1 mt-1 fw-bold">
                <span>Total Payable:</span>
                <span><fmt:formatNumber value="${loan.totalPayable}" type="currency" currencySymbol="₹" /></span>
            </div>
        </div>
    </div>

    <h6 class="text-uppercase small fw-bold text-muted mb-2">Pledged Gold Collateral Schedule</h6>
    <table class="table table-bordered table-sm mb-4">
        <thead class="table-light">
            <tr>
                <th>Gold Code</th>
                <th>Item Type &amp; Description</th>
                <th class="text-end">Net Wt (g)</th>
                <th class="text-center">Purity</th>
                <th class="text-end">Appraised Value</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="g" items="${loan.goldItems}">
                <tr>
                    <td><c:out value="${g.goldCode}" /></td>
                    <td><c:out value="${g.itemType}" /> — <c:out value="${g.description}" /></td>
                    <td class="text-end"><c:out value="${g.netWeight}" /></td>
                    <td class="text-center"><c:out value="${g.purityCarats}" />K (<c:out value="${g.purityPercentage}" />%)</td>
                    <td class="text-end fw-semibold"><fmt:formatNumber value="${g.estimatedValue}" type="currency" currencySymbol="₹" /></td>
                </tr>
            </c:forEach>
        </tbody>
        <tfoot>
            <tr class="table-light fw-bold">
                <td colspan="4" class="text-end">Total Appraised Gold Value (LTV <c:out value="${loan.ltvPercentage}" />%):</td>
                <td class="text-end"><fmt:formatNumber value="${loan.totalGoldValue}" type="currency" currencySymbol="₹" /></td>
            </tr>
        </tfoot>
    </table>

    <div class="row pt-4 mt-4 border-top small text-muted">
        <div class="col-6">
            <div>_____________________________</div>
            <div class="mt-1">Borrower Signature</div>
        </div>
        <div class="col-6 text-end">
            <div>_____________________________</div>
            <div class="mt-1">Authorized Branch Officer (<c:out value="${loan.approvedByName != null ? loan.approvedByName : sessionScope.loggedInAdmin.fullName}" />)</div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
