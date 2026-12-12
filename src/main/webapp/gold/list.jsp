<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Gold Vault & Pledges | AurumVault" />
<c:set var="pageHeading" value="Gold Pledge Vault" />
<c:set var="pageSubheading" value="Assess collateral weight, carat purity, market valuation, and custody status" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="bank-card p-3 p-md-4 mb-4">
    <div class="row g-3 align-items-center justify-content-between">
        <div class="col-lg-8">
            <form action="${pageContext.request.contextPath}/gold" method="get" class="row g-2">
                <div class="col-md-6">
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                        <input type="text" name="search" class="form-control"
                               value="<c:out value='${searchQuery}' />"
                               placeholder="Search Gold Code, Item Type, or Customer...">
                    </div>
                </div>
                <div class="col-md-3">
                    <select name="status" class="form-select">
                        <option value="ALL" ${statusFilter == 'ALL' ? 'selected' : ''}>All Statuses</option>
                        <option value="AVAILABLE" ${statusFilter == 'AVAILABLE' ? 'selected' : ''}>Available</option>
                        <option value="PLEDGED" ${statusFilter == 'PLEDGED' ? 'selected' : ''}>Pledged</option>
                        <option value="RELEASED" ${statusFilter == 'RELEASED' ? 'selected' : ''}>Released</option>
                    </select>
                </div>
                <div class="col-md-3 d-flex gap-2">
                    <button type="submit" class="btn btn-navy flex-fill">Filter</button>
                    <a href="${pageContext.request.contextPath}/gold" class="btn btn-outline-secondary">Reset</a>
                </div>
            </form>
        </div>
        <div class="col-lg-4 text-lg-end">
            <a href="${pageContext.request.contextPath}/gold?action=new" class="btn btn-gold">
                <i class="bi bi-plus-circle-fill me-1"></i> Add Gold Pledge
            </a>
        </div>
    </div>
</div>

<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom d-flex justify-content-between align-items-center bg-white">
        <h6 class="fw-bold mb-0"><i class="bi bi-gem text-warning me-2"></i>Gold Collateral Registry</h6>
        <span class="badge bg-light text-dark border">${goldList.size()} Item(s)</span>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>Gold ID</th>
                    <th>Customer</th>
                    <th>Item &amp; Description</th>
                    <th>Gross / Net Wt</th>
                    <th>Purity</th>
                    <th>Rate/g</th>
                    <th>Estimated Value</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty goldList}">
                        <tr><td colspan="9" class="text-center text-muted py-5">No gold collateral items found.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="g" items="${goldList}">
                            <tr>
                                <td>
                                    <div class="fw-bold text-dark"><c:out value="${g.goldCode}" /></div>
                                    <small class="text-muted"><c:out value="${g.pledgeDate}" /></small>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/customers?action=view&id=${g.customerId}" class="fw-semibold text-decoration-none">
                                        <c:out value="${g.customerName}" />
                                    </a>
                                    <div class="small text-muted"><c:out value="${g.customerCode}" /></div>
                                </td>
                                <td>
                                    <div class="fw-semibold"><c:out value="${g.itemType}" /></div>
                                    <small class="text-muted"><c:out value="${g.description}" /></small>
                                </td>
                                <td>
                                    <div><c:out value="${g.grossWeight}" /> g <span class="text-muted small">gross</span></div>
                                    <div class="fw-semibold"><c:out value="${g.netWeight}" /> g <span class="text-muted small">net</span></div>
                                </td>
                                <td>
                                    <span class="badge bg-dark text-warning"><c:out value="${g.purityCarats}" />K</span>
                                    <div class="small text-muted"><c:out value="${g.purityPercentage}" />%</div>
                                </td>
                                <td><fmt:formatNumber value="${g.marketPricePerGram}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-bold text-dark"><fmt:formatNumber value="${g.estimatedValue}" type="currency" currencySymbol="₹" /></td>
                                <td><span class="badge-status status-${g.status}"><c:out value="${g.status}" /></span></td>
                                <td class="text-end">
                                    <c:choose>
                                        <c:when test="${g.status == 'AVAILABLE'}">
                                            <div class="btn-group btn-group-sm">
                                                <a href="${pageContext.request.contextPath}/gold?action=edit&id=${g.goldId}" class="btn btn-outline-secondary" title="Edit">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                                <button type="button" class="btn btn-outline-danger" title="Delete"
                                                        data-confirm-form="delGoldForm-${g.goldId}"
                                                        data-confirm-message="Remove gold item ${g.goldCode} (${g.itemType})?">
                                                    <i class="bi bi-trash"></i>
                                                </button>
                                            </div>
                                            <form id="delGoldForm-${g.goldId}" action="${pageContext.request.contextPath}/gold" method="post" class="d-none">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="goldId" value="${g.goldId}">
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted small"><i class="bi bi-lock-fill me-1"></i>Locked</span>
                                        </c:otherwise>
                                    </c:choose>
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
