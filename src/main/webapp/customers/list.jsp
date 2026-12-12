<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Customer Management | AurumVault" />
<c:set var="pageHeading" value="Customer Directory" />
<c:set var="pageSubheading" value="Manage KYC-verified borrowers, search profiles, and pledge history" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="bank-card p-3 p-md-4 mb-4">
    <div class="row g-3 align-items-center justify-content-between">
        <div class="col-md-7">
            <form action="${pageContext.request.contextPath}/customers" method="get" class="d-flex gap-2">
                <div class="input-group">
                    <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                    <input type="text" name="search" class="form-control"
                           value="<c:out value='${searchQuery}' />"
                           placeholder="Search by Customer ID, Code, Full Name, or Phone Number...">
                </div>
                <button type="submit" class="btn btn-navy px-3">Search</button>
                <c:if test="${not empty searchQuery}">
                    <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline-secondary">Reset</a>
                </c:if>
            </form>
        </div>
        <div class="col-md-5 text-md-end">
            <a href="${pageContext.request.contextPath}/customers?action=new" class="btn btn-gold">
                <i class="bi bi-person-plus-fill me-1"></i> Register Customer
            </a>
        </div>
    </div>
</div>

<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom d-flex justify-content-between align-items-center bg-white">
        <h6 class="fw-bold mb-0"><i class="bi bi-people-fill text-warning me-2"></i>Registered Customers</h6>
        <span class="badge bg-light text-dark border">${customers.size()} Record(s)</span>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>ID / Code</th>
                    <th>Full Name</th>
                    <th>Phone &amp; Email</th>
                    <th>ID Proof Ref</th>
                    <th>Active Loans</th>
                    <th>Registered</th>
                    <th class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty customers}">
                        <tr>
                            <td colspan="7" class="text-center text-muted py-5">
                                <i class="bi bi-inbox fs-2 d-block mb-2"></i>
                                No customer records found matching your criteria.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="c" items="${customers}">
                            <tr>
                                <td>
                                    <div class="fw-bold text-dark"><c:out value="${c.customerCode}" /></div>
                                    <small class="text-muted">ID #<c:out value="${c.customerId}" /></small>
                                </td>
                                <td>
                                    <div class="fw-semibold text-dark"><c:out value="${c.fullName}" /></div>
                                    <small class="text-muted"><c:out value="${c.gender}" /> · DOB: <c:out value="${c.dateOfBirth}" /></small>
                                </td>
                                <td>
                                    <div><i class="bi bi-telephone me-1 text-muted"></i><c:out value="${c.phone}" /></div>
                                    <small class="text-muted"><c:out value="${c.email != null ? c.email : '—'}" /></small>
                                </td>
                                <td>
                                    <span class="badge bg-light text-dark border"><c:out value="${c.idProofType}" /></span>
                                    <div class="small text-muted mt-1"><c:out value="${c.idProofRef}" /></div>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${c.activeLoanCount > 0}">
                                            <span class="badge bg-warning text-dark"><c:out value="${c.activeLoanCount}" /> Open</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-light text-secondary border">0</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="small text-muted"><c:out value="${c.registrationDate}" /></td>
                                <td class="text-end">
                                    <div class="btn-group btn-group-sm">
                                        <a href="${pageContext.request.contextPath}/customers?action=view&id=${c.customerId}" class="btn btn-outline-primary" title="View Details">
                                            <i class="bi bi-eye"></i>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/customers?action=edit&id=${c.customerId}" class="btn btn-outline-secondary" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <button type="button" class="btn btn-outline-danger" title="Delete"
                                                data-confirm-form="deleteCustForm-${c.customerId}"
                                                data-confirm-message="Delete customer ${c.fullName} (${c.customerCode})? Deletion is blocked if linked gold pledges or loans exist.">
                                            <i class="bi bi-trash"></i>
                                        </button>
                                    </div>
                                    <form id="deleteCustForm-${c.customerId}" action="${pageContext.request.contextPath}/customers" method="post" class="d-none">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="customerId" value="${c.customerId}">
                                    </form>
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
