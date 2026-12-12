<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Executive Dashboard | AurumVault" />
<c:set var="pageHeading" value="Executive Banking Dashboard" />
<c:set var="pageSubheading" value="Live portfolio metrics, collateral exposure, and repayment collections" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<!-- KPI Row 1 -->
<div class="row g-3 mb-4">
    <div class="col-sm-6 col-xl-3">
        <div class="stat-card navy-accent h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-label text-warning">Total Customers</div>
                    <div class="stat-value"><c:out value="${stats.totalCustomers}" /></div>
                </div>
                <div class="stat-icon light-gold"><i class="bi bi-people-fill"></i></div>
            </div>
            <div class="mt-2 small opacity-75">Registered KYC borrowers</div>
        </div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="stat-card gold-accent h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-label text-muted">Total Gold Loans</div>
                    <div class="stat-value text-dark"><c:out value="${stats.totalLoans}" /></div>
                </div>
                <div class="stat-icon gold"><i class="bi bi-bank2"></i></div>
            </div>
            <div class="mt-2 small text-muted">
                <span class="text-success fw-semibold"><c:out value="${stats.activeLoans}" /> Active</span> ·
                <span class="text-warning fw-semibold"><c:out value="${stats.pendingLoans}" /> Pending</span>
            </div>
        </div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="stat-card gold-accent h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-label text-muted">Total Loan Principal</div>
                    <div class="stat-value text-dark">
                        <fmt:formatNumber value="${stats.totalLoanAmount}" type="currency" currencySymbol="₹" maxFractionDigits="0" />
                    </div>
                </div>
                <div class="stat-icon navy"><i class="bi bi-currency-rupee"></i></div>
            </div>
            <div class="mt-2 small text-muted">Sanctioned &amp; disbursed portfolio</div>
        </div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="stat-card gold-accent h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-label text-muted">Outstanding Balance</div>
                    <div class="stat-value text-danger">
                        <fmt:formatNumber value="${stats.totalOutstandingBalance}" type="currency" currencySymbol="₹" maxFractionDigits="0" />
                    </div>
                </div>
                <div class="stat-icon gold"><i class="bi bi-hourglass-split"></i></div>
            </div>
            <div class="mt-2 small text-muted">
                Collected: <strong class="text-success"><fmt:formatNumber value="${stats.totalRepaymentsCollected}" type="currency" currencySymbol="₹" maxFractionDigits="0" /></strong>
            </div>
        </div>
    </div>
</div>

<!-- Secondary KPI strip -->
<div class="row g-3 mb-4">
    <div class="col-md-4">
        <div class="bank-card p-3 d-flex align-items-center justify-content-between">
            <div>
                <div class="small text-muted fw-semibold text-uppercase">Active Loans</div>
                <div class="fs-4 fw-bold text-success"><c:out value="${stats.activeLoans}" /></div>
            </div>
            <a href="${pageContext.request.contextPath}/loans?status=ACTIVE" class="btn btn-sm btn-outline-success">View Active</a>
        </div>
    </div>
    <div class="col-md-4">
        <div class="bank-card p-3 d-flex align-items-center justify-content-between">
            <div>
                <div class="small text-muted fw-semibold text-uppercase">Pending Applications</div>
                <div class="fs-4 fw-bold text-warning"><c:out value="${stats.pendingLoans}" /></div>
            </div>
            <a href="${pageContext.request.contextPath}/loans?status=PENDING" class="btn btn-sm btn-outline-warning text-dark">Review Queue</a>
        </div>
    </div>
    <div class="col-md-4">
        <div class="bank-card p-3 d-flex align-items-center justify-content-between">
            <div>
                <div class="small text-muted fw-semibold text-uppercase">Pledged Gold Collateral</div>
                <div class="fs-4 fw-bold text-dark">
                    <fmt:formatNumber value="${stats.totalPledgedGoldValue}" type="currency" currencySymbol="₹" maxFractionDigits="0" />
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/gold?status=PLEDGED" class="btn btn-sm btn-outline-dark">Vault Custody</a>
        </div>
    </div>
</div>

<!-- Charts Row -->
<div class="row g-3 mb-4">
    <div class="col-lg-5">
        <div class="bank-card p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h6 class="fw-bold mb-0"><i class="bi bi-pie-chart-fill text-warning me-2"></i>Loan Status Distribution</h6>
                <span class="badge bg-light text-dark border">Live MySQL</span>
            </div>
            <div style="height: 270px; position: relative;">
                <canvas id="loanStatusChart"></canvas>
            </div>
        </div>
    </div>
    <div class="col-lg-7">
        <div class="bank-card p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h6 class="fw-bold mb-0"><i class="bi bi-bar-chart-fill text-warning me-2"></i>Monthly Repayment Collections</h6>
                <a href="${pageContext.request.contextPath}/reports?type=repayments" class="small text-decoration-none fw-semibold">Full Report &rarr;</a>
            </div>
            <div style="height: 270px; position: relative;">
                <canvas id="monthlyRepaymentChart"></canvas>
            </div>
        </div>
    </div>
</div>

<!-- Tables Row -->
<div class="row g-3">
    <div class="col-lg-7">
        <div class="bank-card overflow-hidden h-100">
            <div class="p-3 px-4 border-bottom d-flex justify-content-between align-items-center bg-white">
                <h6 class="fw-bold mb-0"><i class="bi bi-receipt text-warning me-2"></i>Recent Repayment Transactions</h6>
                <a href="${pageContext.request.contextPath}/repayments" class="btn btn-sm btn-navy">Record Payment</a>
            </div>
            <div class="table-responsive">
                <table class="table table-banking mb-0">
                    <thead>
                        <tr>
                            <th>Txn ID</th>
                            <th>Loan #</th>
                            <th>Customer</th>
                            <th>Mode</th>
                            <th class="text-end">Amount</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty stats.recentTransactions}">
                                <tr><td colspan="5" class="text-center text-muted py-4">No repayment transactions recorded yet.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="t" items="${stats.recentTransactions}">
                                    <tr>
                                        <td><span class="fw-semibold text-dark"><c:out value="${t.transactionId}" /></span></td>
                                        <td><a href="${pageContext.request.contextPath}/loans?action=view&id=${t.loanId}" class="text-decoration-none fw-semibold"><c:out value="${t.loanNumber}" /></a></td>
                                        <td><c:out value="${t.customerName}" /></td>
                                        <td><span class="badge bg-light text-dark border"><c:out value="${t.paymentMode}" /></span></td>
                                        <td class="text-end fw-bold text-success">
                                            <fmt:formatNumber value="${t.amountPaid}" type="currency" currencySymbol="₹" />
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="bank-card overflow-hidden h-100">
            <div class="p-3 px-4 border-bottom d-flex justify-content-between align-items-center bg-white">
                <h6 class="fw-bold mb-0"><i class="bi bi-person-plus-fill text-warning me-2"></i>Recently Registered Customers</h6>
                <a href="${pageContext.request.contextPath}/customers?action=new" class="btn btn-sm btn-outline-dark">Add New</a>
            </div>
            <div class="table-responsive">
                <table class="table table-banking mb-0">
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Name</th>
                            <th>Phone</th>
                            <th>Joined</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty stats.recentCustomers}">
                                <tr><td colspan="4" class="text-center text-muted py-4">No customers registered yet.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="c" items="${stats.recentCustomers}">
                                    <tr>
                                        <td><span class="badge bg-light text-dark border"><c:out value="${c.customerCode}" /></span></td>
                                        <td><a href="${pageContext.request.contextPath}/customers?action=view&id=${c.customerId}" class="text-decoration-none fw-semibold"><c:out value="${c.fullName}" /></a></td>
                                        <td><c:out value="${c.phone}" /></td>
                                        <td class="small text-muted"><c:out value="${c.registrationDate}" /></td>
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

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script>
    (function () {
        const statusLabels = ${statusLabelsJson != null ? statusLabelsJson : '[]'};
        const statusValues = ${statusValuesJson != null ? statusValuesJson : '[]'};
        const monthLabels = ${monthLabelsJson != null ? monthLabelsJson : '[]'};
        const monthAmounts = (${monthAmountsJson != null ? monthAmountsJson : '[]'}).map(Number);

        const statusCtx = document.getElementById("loanStatusChart");
        if (statusCtx) {
            new Chart(statusCtx, {
                type: "doughnut",
                data: {
                    labels: statusLabels,
                    datasets: [{
                        data: statusValues,
                        backgroundColor: ["#16a34a", "#f59e0b", "#2563eb", "#64748b", "#dc2626"],
                        borderWidth: 2,
                        borderColor: "#ffffff"
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: "bottom" }
                    },
                    cutout: "62%"
                }
            });
        }

        const monthlyCtx = document.getElementById("monthlyRepaymentChart");
        if (monthlyCtx) {
            new Chart(monthlyCtx, {
                type: "bar",
                data: {
                    labels: monthLabels,
                    datasets: [{
                        label: "Repayments Collected (₹)",
                        data: monthAmounts,
                        backgroundColor: "rgba(17, 34, 64, 0.88)",
                        borderColor: "#d4af37",
                        borderWidth: 2,
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: function (val) { return "₹" + Number(val).toLocaleString("en-IN"); }
                            }
                        }
                    }
                }
            });
        }
    })();
</script>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
