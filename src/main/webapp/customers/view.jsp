<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${customer.fullName} | Customer Profile" />
<c:set var="pageHeading" value="Customer Profile: ${customer.customerCode}" />
<c:set var="pageSubheading" value="KYC summary, pledged gold inventory, and linked loan accounts" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-4">
    <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to Customers
    </a>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/gold?action=new&customerId=${customer.customerId}" class="btn btn-outline-dark btn-sm">
            <i class="bi bi-gem me-1"></i> Pledge Gold
        </a>
        <a href="${pageContext.request.contextPath}/loans?action=new&customerId=${customer.customerId}" class="btn btn-gold btn-sm">
            <i class="bi bi-plus-circle me-1"></i> New Loan Application
        </a>
        <a href="${pageContext.request.contextPath}/customers?action=edit&id=${customer.customerId}" class="btn btn-navy btn-sm">
            <i class="bi bi-pencil me-1"></i> Edit Profile
        </a>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-lg-5">
        <div class="bank-card p-4 h-100">
            <div class="d-flex align-items-center gap-3 mb-3 pb-3 border-bottom">
                <div class="admin-avatar" style="width: 52px; height: 52px; font-size: 1.2rem;">
                    <c:out value="${customer.fullName.substring(0, 1)}" />
                </div>
                <div>
                    <h5 class="fw-bold mb-0"><c:out value="${customer.fullName}" /></h5>
                    <span class="badge bg-dark text-warning"><c:out value="${customer.customerCode}" /></span>
                </div>
            </div>
            <dl class="row mb-0 small">
                <dt class="col-5 text-muted mb-2">Customer ID</dt>
                <dd class="col-7 fw-semibold mb-2">#<c:out value="${customer.customerId}" /></dd>

                <dt class="col-5 text-muted mb-2">Phone Number</dt>
                <dd class="col-7 fw-semibold mb-2"><c:out value="${customer.phone}" /></dd>

                <dt class="col-5 text-muted mb-2">Email</dt>
                <dd class="col-7 mb-2"><c:out value="${customer.email != null ? customer.email : '—'}" /></dd>

                <dt class="col-5 text-muted mb-2">DOB / Gender</dt>
                <dd class="col-7 mb-2"><c:out value="${customer.dateOfBirth}" /> (<c:out value="${customer.gender}" />)</dd>

                <dt class="col-5 text-muted mb-2">KYC Reference</dt>
                <dd class="col-7 mb-2"><c:out value="${customer.idProofType}" />: <strong><c:out value="${customer.idProofRef}" /></strong></dd>

                <dt class="col-5 text-muted mb-2">Registered On</dt>
                <dd class="col-7 mb-2"><c:out value="${customer.registrationDate}" /></dd>

                <dt class="col-5 text-muted">Address</dt>
                <dd class="col-7 mb-0"><c:out value="${customer.address}" /></dd>
            </dl>
        </div>
    </div>

    <div class="col-lg-7">
        <div class="bank-card overflow-hidden h-100">
            <div class="p-3 px-4 border-bottom d-flex justify-content-between align-items-center bg-white">
                <h6 class="fw-bold mb-0"><i class="bi bi-award text-warning me-2"></i>Pledged Gold Items (${goldItems.size()})</h6>
                <a href="${pageContext.request.contextPath}/gold?action=new&customerId=${customer.customerId}" class="btn btn-sm btn-outline-dark">+ Add Gold</a>
            </div>
            <div class="table-responsive">
                <table class="table table-banking mb-0">
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Item</th>
                            <th>Net Wt / Purity</th>
                            <th>Est. Value</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty goldItems}">
                                <tr><td colspan="5" class="text-center text-muted py-4">No gold items pledged by this customer yet.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="g" items="${goldItems}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${g.goldCode}" /></td>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${g.itemType}" /></div>
                                            <small class="text-muted"><c:out value="${g.description}" /></small>
                                        </td>
                                        <td><c:out value="${g.netWeight}" />g · <c:out value="${g.purityCarats}" />K</td>
                                        <td class="fw-bold"><fmt:formatNumber value="${g.estimatedValue}" type="currency" currencySymbol="₹" /></td>
                                        <td><span class="badge-status status-${g.status}"><c:out value="${g.status}" /></span></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom bg-white">
        <h6 class="fw-bold mb-0"><i class="bi bi-bank text-warning me-2"></i>Customer Loan Accounts (${loans.size()})</h6>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>Loan #</th>
                    <th>Principal</th>
                    <th>Rate / Term</th>
                    <th>Total Payable</th>
                    <th>Paid</th>
                    <th>Outstanding</th>
                    <th>Status</th>
                    <th class="text-end">Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty loans}">
                        <tr><td colspan="8" class="text-center text-muted py-4">No loan applications linked to this customer.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="l" items="${loans}">
                            <tr>
                                <td class="fw-bold"><c:out value="${l.loanNumber}" /></td>
                                <td><fmt:formatNumber value="${l.principalAmount}" type="currency" currencySymbol="₹" /></td>
                                <td><c:out value="${l.interestRate}" />% / <c:out value="${l.durationMonths}" />m</td>
                                <td><fmt:formatNumber value="${l.totalPayable}" type="currency" currencySymbol="₹" /></td>
                                <td class="text-success"><fmt:formatNumber value="${l.amountPaid}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-bold text-danger"><fmt:formatNumber value="${l.outstandingBalance}" type="currency" currencySymbol="₹" /></td>
                                <td><span class="badge-status status-${l.status}"><c:out value="${l.status}" /></span></td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/loans?action=view&id=${l.loanId}" class="btn btn-sm btn-outline-primary">Details</a>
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
