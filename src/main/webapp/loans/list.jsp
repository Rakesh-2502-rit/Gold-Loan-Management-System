<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Gold Loans | AurumVault" />
<c:set var="pageHeading" value="Gold Loan Portfolio" />
<c:set var="pageSubheading" value="Underwrite applications, sanction loans, and track active balances (Configured LTV: ${ltvPercentage}%)" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="bank-card p-3 p-md-4 mb-4">
    <div class="row g-3 align-items-end justify-content-between">
        <div class="col-lg-9">
            <form action="${pageContext.request.contextPath}/loans" method="get" class="row g-2 align-items-end">
                <div class="col-md-4">
                    <label class="form-label small fw-semibold text-muted mb-1">Search</label>
                    <input type="text" name="search" class="form-control"
                           value="<c:out value='${searchQuery}' />"
                           placeholder="Loan #, Customer Name, Phone...">
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold text-muted mb-1">Status</label>
                    <select name="status" class="form-select">
                        <option value="ALL" ${statusFilter == 'ALL' ? 'selected' : ''}>All Statuses</option>
                        <option value="PENDING" ${statusFilter == 'PENDING' ? 'selected' : ''}>PENDING</option>
                        <option value="APPROVED" ${statusFilter == 'APPROVED' ? 'selected' : ''}>APPROVED</option>
                        <option value="ACTIVE" ${statusFilter == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                        <option value="CLOSED" ${statusFilter == 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                        <option value="REJECTED" ${statusFilter == 'REJECTED' ? 'selected' : ''}>REJECTED</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold text-muted mb-1">From Date</label>
                    <input type="date" name="fromDate" class="form-control" value="<c:out value='${fromDate}' />">
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold text-muted mb-1">To Date</label>
                    <input type="date" name="toDate" class="form-control" value="<c:out value='${toDate}' />">
                </div>
                <div class="col-md-2 d-flex gap-2">
                    <button type="submit" class="btn btn-navy flex-fill">Filter</button>
                    <a href="${pageContext.request.contextPath}/loans" class="btn btn-outline-secondary" title="Reset"><i class="bi bi-arrow-clockwise"></i></a>
                </div>
            </form>
        </div>
        <div class="col-lg-3 text-lg-end">
            <a href="${pageContext.request.contextPath}/loans?action=new" class="btn btn-gold w-100 w-lg-auto">
                <i class="bi bi-plus-circle-fill me-1"></i> New Loan Application
            </a>
        </div>
    </div>
</div>

<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom d-flex justify-content-between align-items-center bg-white">
        <h6 class="fw-bold mb-0"><i class="bi bi-bank text-warning me-2"></i>Loan Accounts</h6>
        <span class="badge bg-light text-dark border">${loans.size()} Account(s)</span>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>Loan #</th>
                    <th>Customer</th>
                    <th>Gold Value</th>
                    <th>Principal</th>
                    <th>Interest</th>
                    <th>Total Payable</th>
                    <th>Outstanding</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty loans}">
                        <tr><td colspan="9" class="text-center text-muted py-5">No gold loan records match the current filters.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="l" items="${loans}">
                            <tr>
                                <td>
                                    <a href="${pageContext.request.contextPath}/loans?action=view&id=${l.loanId}" class="fw-bold text-decoration-none">
                                        <c:out value="${l.loanNumber}" />
                                    </a>
                                    <div class="small text-muted"><c:out value="${l.applicationDate}" /></div>
                                </td>
                                <td>
                                    <div class="fw-semibold"><c:out value="${l.customerName}" /></div>
                                    <small class="text-muted"><c:out value="${l.customerCode}" /> · <c:out value="${l.customerPhone}" /></small>
                                </td>
                                <td><fmt:formatNumber value="${l.totalGoldValue}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-semibold"><fmt:formatNumber value="${l.principalAmount}" type="currency" currencySymbol="₹" /></td>
                                <td>
                                    <div><fmt:formatNumber value="${l.interestAmount}" type="currency" currencySymbol="₹" /></div>
                                    <small class="text-muted"><c:out value="${l.interestRate}" />% / <c:out value="${l.durationMonths}" />m</small>
                                </td>
                                <td class="fw-semibold"><fmt:formatNumber value="${l.totalPayable}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-bold ${l.outstandingBalance.signum() > 0 ? 'text-danger' : 'text-success'}">
                                    <fmt:formatNumber value="${l.outstandingBalance}" type="currency" currencySymbol="₹" />
                                </td>
                                <td><span class="badge-status status-${l.status}"><c:out value="${l.status}" /></span></td>
                                <td class="text-end">
                                    <div class="btn-group btn-group-sm">
                                        <a href="${pageContext.request.contextPath}/loans?action=view&id=${l.loanId}" class="btn btn-outline-primary" title="View &amp; Manage">
                                            <i class="bi bi-eye"></i> Manage
                                        </a>
                                        <a href="${pageContext.request.contextPath}/loans?action=receipt&id=${l.loanId}" class="btn btn-outline-dark" title="Printable Receipt">
                                            <i class="bi bi-printer"></i>
                                        </a>
                                    </div>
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
