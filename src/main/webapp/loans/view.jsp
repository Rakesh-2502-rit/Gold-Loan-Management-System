<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${loan.loanNumber} | Loan Details" />
<c:set var="pageHeading" value="Loan Account: ${loan.loanNumber}" />
<c:set var="pageSubheading" value="Collateral appraisal, simple interest breakdown, and sanction lifecycle" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-4">
    <a href="${pageContext.request.contextPath}/loans" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to Loans
    </a>
    <div class="d-flex flex-wrap gap-2">
        <c:if test="${loan.status == 'ACTIVE'}">
            <a href="${pageContext.request.contextPath}/repayments?loanQuery=${loan.loanNumber}" class="btn btn-success btn-sm">
                <i class="bi bi-cash-coin me-1"></i> Record Repayment
            </a>
        </c:if>
        <a href="${pageContext.request.contextPath}/loans?action=receipt&id=${loan.loanId}" class="btn btn-navy btn-sm">
            <i class="bi bi-printer me-1"></i> Printable Loan Receipt
        </a>
    </div>
</div>

<!-- Top Summary Row -->
<div class="row g-3 mb-4">
    <div class="col-lg-7">
        <div class="bank-card p-4 h-100">
            <div class="d-flex justify-content-between align-items-start border-bottom pb-3 mb-3">
                <div>
                    <h5 class="fw-bold mb-1"><c:out value="${loan.loanNumber}" /></h5>
                    <div class="text-muted small">
                        Borrower: <a href="${pageContext.request.contextPath}/customers?action=view&id=${loan.customerId}" class="fw-semibold text-decoration-none"><c:out value="${loan.customerName}" /></a>
                        (<c:out value="${loan.customerCode}" /> · <c:out value="${loan.customerPhone}" />)
                    </div>
                </div>
                <span class="badge-status status-${loan.status} fs-6"><c:out value="${loan.status}" /></span>
            </div>

            <h6 class="fw-bold text-uppercase small text-muted mb-3">Simple Interest &amp; Repayment Breakdown</h6>
            <div class="row g-3">
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border">
                        <div class="small text-muted">Principal Amount (P)</div>
                        <div class="fs-5 fw-bold"><fmt:formatNumber value="${loan.principalAmount}" type="currency" currencySymbol="₹" /></div>
                    </div>
                </div>
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border">
                        <div class="small text-muted">Rate &amp; Duration (R × T)</div>
                        <div class="fs-5 fw-bold"><c:out value="${loan.interestRate}" />% p.a. · <c:out value="${loan.durationMonths}" /> Months</div>
                    </div>
                </div>
                <div class="col-sm-4">
                    <div class="p-3 bg-light rounded-3 border">
                        <div class="small text-muted">Simple Interest (P×R×T/100)</div>
                        <div class="fs-6 fw-bold text-primary"><fmt:formatNumber value="${loan.interestAmount}" type="currency" currencySymbol="₹" /></div>
                    </div>
                </div>
                <div class="col-sm-4">
                    <div class="p-3 bg-light rounded-3 border">
                        <div class="small text-muted">Total Payable (P + I)</div>
                        <div class="fs-6 fw-bold text-dark"><fmt:formatNumber value="${loan.totalPayable}" type="currency" currencySymbol="₹" /></div>
                    </div>
                </div>
                <div class="col-sm-4">
                    <div class="p-3 rounded-3 border" style="background: #fff8e6;">
                        <div class="small text-muted">Outstanding Balance</div>
                        <div class="fs-6 fw-bold text-danger"><fmt:formatNumber value="${loan.outstandingBalance}" type="currency" currencySymbol="₹" /></div>
                    </div>
                </div>
            </div>

            <div class="row g-2 mt-3 small text-muted">
                <div class="col-sm-6"><strong>Total Pledged Gold Value:</strong> <fmt:formatNumber value="${loan.totalGoldValue}" type="currency" currencySymbol="₹" /></div>
                <div class="col-sm-6"><strong>Eligible Limit (<c:out value="${loan.ltvPercentage}" />% LTV):</strong> <fmt:formatNumber value="${loan.eligibleAmount}" type="currency" currencySymbol="₹" /></div>
                <div class="col-sm-6"><strong>Amount Already Paid:</strong> <span class="text-success fw-semibold"><fmt:formatNumber value="${loan.amountPaid}" type="currency" currencySymbol="₹" /></span></div>
                <div class="col-sm-6"><strong>Application Date:</strong> <c:out value="${loan.applicationDate}" /></div>
                <c:if test="${loan.disbursementDate != null}">
                    <div class="col-sm-6"><strong>Disbursed On:</strong> <c:out value="${loan.disbursementDate}" /></div>
                </c:if>
                <c:if test="${loan.dueDate != null}">
                    <div class="col-sm-6"><strong>Maturity / Due Date:</strong> <c:out value="${loan.dueDate}" /></div>
                </c:if>
                <c:if test="${loan.closedDate != null}">
                    <div class="col-sm-6"><strong>Closed Date:</strong> <span class="text-success fw-semibold"><c:out value="${loan.closedDate}" /></span></div>
                </c:if>
                <c:if test="${not empty loan.remarks}">
                    <div class="col-12 mt-2"><strong>Remarks:</strong> <c:out value="${loan.remarks}" /></div>
                </c:if>
            </div>
        </div>
    </div>

    <!-- Approval / Workflow Actions -->
    <div class="col-lg-5">
        <div class="bank-card p-4 h-100 d-flex flex-column justify-content-between">
            <div>
                <h6 class="fw-bold mb-3"><i class="bi bi-shield-check text-warning me-2"></i>Underwriting &amp; Loan Lifecycle</h6>
                <c:choose>
                    <c:when test="${loan.status == 'PENDING'}">
                        <p class="small text-muted">
                            Principal requested is within the <strong><c:out value="${loan.ltvPercentage}" />% LTV</strong> limit. Choose an action below:
                        </p>
                        <form id="approveDisburseForm" action="${pageContext.request.contextPath}/loans" method="post" class="mb-2">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="approve">
                            <input type="hidden" name="loanId" value="${loan.loanId}">
                            <div class="mb-2">
                                <input type="text" name="remarks" class="form-control form-control-sm" placeholder="Optional approval remarks...">
                            </div>
                            <button type="submit" class="btn btn-success w-100 mb-2">
                                <i class="bi bi-check-circle-fill me-1"></i> Approve &amp; Disburse (Set ACTIVE)
                            </button>
                        </form>
                        <form action="${pageContext.request.contextPath}/loans" method="post" class="mb-2">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="sanctionOnly">
                            <input type="hidden" name="loanId" value="${loan.loanId}">
                            <button type="submit" class="btn btn-outline-primary w-100 btn-sm">
                                <i class="bi bi-stamp me-1"></i> Sanction Only (Set APPROVED)
                            </button>
                        </form>
                        <form id="rejectLoanForm" action="${pageContext.request.contextPath}/loans" method="post" class="mt-3 pt-3 border-top">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="reject">
                            <input type="hidden" name="loanId" value="${loan.loanId}">
                            <div class="input-group input-group-sm">
                                <input type="text" name="remarks" class="form-control" placeholder="Reason for rejection...">
                                <button type="button" class="btn btn-outline-danger"
                                        data-confirm-form="rejectLoanForm"
                                        data-confirm-message="Reject loan ${loan.loanNumber}? Pledged gold items will return to AVAILABLE status.">
                                    <i class="bi bi-x-circle me-1"></i> Reject
                                </button>
                            </div>
                        </form>
                    </c:when>
                    <c:when test="${loan.status == 'APPROVED'}">
                        <p class="small text-muted">This loan is sanctioned (APPROVED) and ready for disbursement.</p>
                        <form action="${pageContext.request.contextPath}/loans" method="post" class="mb-2">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="disburse">
                            <input type="hidden" name="loanId" value="${loan.loanId}">
                            <button type="submit" class="btn btn-success w-100">
                                <i class="bi bi-cash-stack me-1"></i> Disburse Funds (Activate Loan)
                            </button>
                        </form>
                    </c:when>
                    <c:when test="${loan.status == 'ACTIVE'}">
                        <div class="alert alert-success small mb-3">
                            <i class="bi bi-check2-circle me-1"></i> Loan is <strong>ACTIVE</strong>. Repayments can be collected at any time.
                        </div>
                        <a href="${pageContext.request.contextPath}/repayments?loanQuery=${loan.loanNumber}" class="btn btn-navy w-100">
                            <i class="bi bi-cash-coin me-1"></i> Go to Repayment Counter
                        </a>
                    </c:when>
                    <c:when test="${loan.status == 'CLOSED'}">
                        <div class="alert alert-secondary small mb-0">
                            <i class="bi bi-lock-fill me-1"></i> Loan is <strong>CLOSED</strong> after full settlement. Pledged gold items are marked <strong>RELEASED</strong>.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-danger small mb-0">
                            <i class="bi bi-x-octagon me-1"></i> Loan application was <strong>REJECTED</strong>.
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="small text-muted pt-3 border-top mt-3">
                Approved By: <strong><c:out value="${loan.approvedByName != null ? loan.approvedByName : 'Pending Officer Review'}" /></strong>
            </div>
        </div>
    </div>
</div>

<!-- Pledged Gold Items -->
<div class="bank-card overflow-hidden mb-4">
    <div class="p-3 px-4 border-bottom bg-white">
        <h6 class="fw-bold mb-0"><i class="bi bi-gem text-warning me-2"></i>Pledged Gold Collateral (${loan.goldItems.size()} Item(s))</h6>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>Gold Code</th>
                    <th>Item Type</th>
                    <th>Description</th>
                    <th>Net Weight</th>
                    <th>Purity</th>
                    <th>Estimated Value</th>
                    <th>Custody Status</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="g" items="${loan.goldItems}">
                    <tr>
                        <td class="fw-bold"><c:out value="${g.goldCode}" /></td>
                        <td><c:out value="${g.itemType}" /></td>
                        <td><c:out value="${g.description}" /></td>
                        <td><c:out value="${g.netWeight}" /> g</td>
                        <td><c:out value="${g.purityCarats}" />K (<c:out value="${g.purityPercentage}" />%)</td>
                        <td class="fw-bold"><fmt:formatNumber value="${g.estimatedValue}" type="currency" currencySymbol="₹" /></td>
                        <td><span class="badge-status status-${g.status}"><c:out value="${g.status}" /></span></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<!-- Repayment History -->
<div class="bank-card overflow-hidden">
    <div class="p-3 px-4 border-bottom bg-white">
        <h6 class="fw-bold mb-0"><i class="bi bi-clock-history text-warning me-2"></i>Loan Repayment History (${repayments.size()})</h6>
    </div>
    <div class="table-responsive">
        <table class="table table-banking mb-0">
            <thead>
                <tr>
                    <th>Transaction ID</th>
                    <th>Date &amp; Time</th>
                    <th>Mode</th>
                    <th>Amount Paid</th>
                    <th>Balance After</th>
                    <th class="text-end">Receipt</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty repayments}">
                        <tr><td colspan="6" class="text-center text-muted py-4">No repayments recorded for this loan yet.</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${repayments}">
                            <tr>
                                <td class="fw-bold"><c:out value="${r.transactionId}" /></td>
                                <td><c:out value="${r.paymentDate}" /></td>
                                <td><span class="badge bg-light text-dark border"><c:out value="${r.paymentMode}" /></span></td>
                                <td class="fw-bold text-success"><fmt:formatNumber value="${r.amountPaid}" type="currency" currencySymbol="₹" /></td>
                                <td class="fw-semibold"><fmt:formatNumber value="${r.balanceAfter}" type="currency" currencySymbol="₹" /></td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/repayments?action=receipt&id=${r.repaymentId}" class="btn btn-sm btn-outline-dark">
                                        <i class="bi bi-printer"></i> Receipt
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
