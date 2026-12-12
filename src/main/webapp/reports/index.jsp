<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${reportTitle} | AurumVault" />
<c:set var="pageHeading" value="Banking Reports & Audit Exports" />
<c:set var="pageSubheading" value="Filterable portfolio statements with instant print and CSV export" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<!-- Report Selector Tabs -->
<div class="bank-card p-3 mb-4 no-print">
    <div class="d-flex flex-wrap gap-2">
        <a href="${pageContext.request.contextPath}/reports?type=customers" class="btn btn-sm ${reportType == 'customers' ? 'btn-navy' : 'btn-outline-secondary'}">1. Customer Report</a>
        <a href="${pageContext.request.contextPath}/reports?type=active_loans" class="btn btn-sm ${reportType == 'active_loans' ? 'btn-navy' : 'btn-outline-secondary'}">2. Active Loans</a>
        <a href="${pageContext.request.contextPath}/reports?type=closed_loans" class="btn btn-sm ${reportType == 'closed_loans' ? 'btn-navy' : 'btn-outline-secondary'}">3. Closed Loans</a>
        <a href="${pageContext.request.contextPath}/reports?type=pending_loans" class="btn btn-sm ${reportType == 'pending_loans' ? 'btn-navy' : 'btn-outline-secondary'}">4. Pending Loans</a>
        <a href="${pageContext.request.contextPath}/reports?type=repayments" class="btn btn-sm ${reportType == 'repayments' ? 'btn-navy' : 'btn-outline-secondary'}">5. Repayment Report</a>
        <a href="${pageContext.request.contextPath}/reports?type=daily_collection" class="btn btn-sm ${reportType == 'daily_collection' ? 'btn-navy' : 'btn-outline-secondary'}">6. Daily Collection</a>
        <a href="${pageContext.request.contextPath}/reports?type=outstanding" class="btn btn-sm ${reportType == 'outstanding' ? 'btn-navy' : 'btn-outline-secondary'}">7. Outstanding Balance</a>
    </div>
</div>

<!-- Filters & Actions -->
<div class="bank-card p-3 p-md-4 mb-4 no-print">
    <form action="${pageContext.request.contextPath}/reports" method="get" class="row g-2 align-items-end">
        <input type="hidden" name="type" value="<c:out value='${reportType}' />">
        <div class="col-md-4">
            <label class="form-label small fw-semibold text-muted mb-1">Search Keyword</label>
            <input type="text" name="search" class="form-control" value="<c:out value='${searchQuery}' />" placeholder="Name, code, loan #, txn ID...">
        </div>
        <div class="col-md-2">
            <label class="form-label small fw-semibold text-muted mb-1">From Date</label>
            <input type="date" name="fromDate" class="form-control" value="<c:out value='${fromDate}' />">
        </div>
        <div class="col-md-2">
            <label class="form-label small fw-semibold text-muted mb-1">To Date</label>
            <input type="date" name="toDate" class="form-control" value="<c:out value='${toDate}' />">
        </div>
        <div class="col-md-4 d-flex gap-2">
            <button type="submit" class="btn btn-navy"><i class="bi bi-funnel me-1"></i> Apply</button>
            <a href="${pageContext.request.contextPath}/reports?type=${reportType}&search=${searchQuery}&fromDate=${fromDate}&toDate=${toDate}&export=csv"
               class="btn btn-gold"><i class="bi bi-filetype-csv me-1"></i> Export CSV</a>
            <button type="button" onclick="window.print()" class="btn btn-outline-dark">
                <i class="bi bi-printer me-1"></i> Print
            </button>
        </div>
    </form>
</div>

<!-- Report Table -->
<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom bg-white d-flex justify-content-between align-items-center">
        <div>
            <h5 class="fw-bold mb-0"><c:out value="${reportTitle}" /></h5>
            <c:if test="${not empty fromDate || not empty toDate}">
                <small class="text-muted">Period: <c:out value="${not empty fromDate ? fromDate : 'Start'}" /> to <c:out value="${not empty toDate ? toDate : 'Present'}" /></small>
            </c:if>
        </div>
        <c:if test="${totalCollected != null}">
            <span class="badge bg-success fs-6">Total Collected: <fmt:formatNumber value="${totalCollected}" type="currency" currencySymbol="₹" /></span>
        </c:if>
        <c:if test="${totalOutstanding != null}">
            <span class="badge bg-danger fs-6">Total Outstanding: <fmt:formatNumber value="${totalOutstanding}" type="currency" currencySymbol="₹" /></span>
        </c:if>
    </div>

    <div class="table-responsive">
        <c:choose>
            <c:when test="${reportType == 'customers'}">
                <table class="table table-banking mb-0">
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Full Name</th>
                            <th>Phone</th>
                            <th>Email</th>
                            <th>KYC Ref</th>
                            <th>Registered</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="c" items="${customerRows}">
                            <tr>
                                <td class="fw-bold"><c:out value="${c.customerCode}" /></td>
                                <td><c:out value="${c.fullName}" /></td>
                                <td><c:out value="${c.phone}" /></td>
                                <td><c:out value="${c.email != null ? c.email : '—'}" /></td>
                                <td><c:out value="${c.idProofType}" />: <c:out value="${c.idProofRef}" /></td>
                                <td><c:out value="${c.registrationDate}" /></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty customerRows}">
                            <tr><td colspan="6" class="text-center text-muted py-4">No matching customer rows.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </c:when>

            <c:when test="${reportType == 'repayments' || reportType == 'daily_collection'}">
                <table class="table table-banking mb-0">
                    <thead>
                        <tr>
                            <th>Transaction ID</th>
                            <th>Loan #</th>
                            <th>Customer</th>
                            <th>Mode</th>
                            <th>Amount Paid</th>
                            <th>Balance After</th>
                            <th>Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${repaymentRows}">
                            <tr>
                                <td class="fw-bold"><c:out value="${r.transactionId}" /></td>
                                <td><c:out value="${r.loanNumber}" /></td>
                                <td><c:out value="${r.customerName}" /> (<c:out value="${r.customerCode}" />)</td>
                                <td><c:out value="${r.paymentMode}" /></td>
                                <td class="fw-bold text-success"><fmt:formatNumber value="${r.amountPaid}" type="currency" currencySymbol="₹" /></td>
                                <td><fmt:formatNumber value="${r.balanceAfter}" type="currency" currencySymbol="₹" /></td>
                                <td><c:out value="${r.paymentDate}" /></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty repaymentRows}">
                            <tr><td colspan="7" class="text-center text-muted py-4">No repayment transactions found for the selected filter.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </c:when>

            <c:otherwise>
                <table class="table table-banking mb-0">
                    <thead>
                        <tr>
                            <th>Loan #</th>
                            <th>Customer</th>
                            <th>Gold Value</th>
                            <th>Principal</th>
                            <th>Total Payable</th>
                            <th>Paid</th>
                            <th>Outstanding</th>
                            <th>Status</th>
                            <th>App Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="l" items="${loanRows}">
                            <tr>
                                <td class="fw-bold"><c:out value="${l.loanNumber}" /></td>
                                <td><c:out value="${l.customerName}" /> (<c:out value="${l.customerCode}" />)</td>
                                <td><fmt:formatNumber value="${l.totalGoldValue}" type="currency" currencySymbol="₹" /></td>
                                <td><fmt:formatNumber value="${l.principalAmount}" type="currency" currencySymbol="₹" /></td>
                                <td><fmt:formatNumber value="${l.totalPayable}" type="currency" currencySymbol="₹" /></td>
                                <td class="text-success"><fmt:formatNumber value="${l.amountPaid}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-bold text-danger"><fmt:formatNumber value="${l.outstandingBalance}" type="currency" currencySymbol="₹" /></td>
                                <td><span class="badge-status status-${l.status}"><c:out value="${l.status}" /></span></td>
                                <td><c:out value="${l.applicationDate}" /></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty loanRows}">
                            <tr><td colspan="9" class="text-center text-muted py-4">No loan records found for this report.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
