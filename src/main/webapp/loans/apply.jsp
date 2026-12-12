<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="New Loan Application | AurumVault" />
<c:set var="pageHeading" value="New Gold Loan Application" />
<c:set var="pageSubheading" value="Select customer, pledge one or more gold items, and calculate eligible LTV & simple interest" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="bank-card p-4">
            <div class="d-flex justify-content-between align-items-center pb-3 mb-4 border-bottom">
                <h5 class="fw-bold mb-0"><i class="bi bi-file-earmark-plus text-warning me-2"></i>Loan Origination Form</h5>
                <a href="${pageContext.request.contextPath}/loans" class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left me-1"></i> Back to Loans
                </a>
            </div>

            <form action="${pageContext.request.contextPath}/loans" method="post" id="loanApplyForm" class="needs-validation show-loader" novalidate>
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="create">

                <div class="mb-4">
                    <label for="customerId" class="form-label fw-semibold">1. Select Registered Customer <span class="text-danger">*</span></label>
                    <select class="form-select form-select-lg" id="customerId" name="customerId" required>
                        <option value="">-- Choose Customer --</option>
                        <c:forEach var="cust" items="${customers}">
                            <option value="${cust.customerId}" ${selectedCustomerId == cust.customerId ? 'selected' : ''}>
                                <c:out value="${cust.customerCode} - ${cust.fullName} (${cust.phone})" />
                            </option>
                        </c:forEach>
                    </select>
                    <div class="invalid-feedback">Select a customer first.</div>
                </div>

                <div class="mb-4">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <label class="form-label fw-semibold mb-0">2. Select Available Gold Items (Multiple Allowed) <span class="text-danger">*</span></label>
                        <a href="${pageContext.request.contextPath}/gold?action=new" class="small text-decoration-none fw-semibold">+ Add New Gold Pledge</a>
                    </div>
                    <div id="goldItemsContainer" class="border rounded-3 p-3 bg-light">
                        <div class="text-muted small">Select a customer above to load available pledged gold items from MySQL.</div>
                    </div>
                </div>

                <div class="row g-3 mb-4">
                    <div class="col-md-4">
                        <label for="principalAmount" class="form-label fw-semibold">3. Loan Principal (₹) <span class="text-danger">*</span></label>
                        <input type="number" step="0.01" min="1" class="form-control calc-loan" id="principalAmount" name="principalAmount" required>
                        <div class="form-text text-danger fw-semibold d-none" id="ltvErrorMsg">Exceeds eligible LTV limit!</div>
                    </div>
                    <div class="col-md-4">
                        <label for="interestRate" class="form-label fw-semibold">Annual Interest Rate (%) <span class="text-danger">*</span></label>
                        <input type="number" step="0.01" min="0" max="60" class="form-control calc-loan" id="interestRate" name="interestRate"
                               value="<c:out value='${defaultInterestRate}' />" required>
                    </div>
                    <div class="col-md-4">
                        <label for="durationMonths" class="form-label fw-semibold">Duration (Months) <span class="text-danger">*</span></label>
                        <input type="number" min="1" max="60" class="form-control calc-loan" id="durationMonths" name="durationMonths"
                               value="12" required>
                    </div>
                </div>

                <div class="mb-4">
                    <label for="remarks" class="form-label fw-semibold">Underwriting Remarks</label>
                    <textarea class="form-control" id="remarks" name="remarks" rows="2" maxlength="300" placeholder="Optional sanction notes or appraisal reference..."></textarea>
                </div>

                <div class="d-flex justify-content-end gap-2 pt-3 border-top">
                    <a href="${pageContext.request.contextPath}/loans" class="btn btn-outline-secondary px-4">Cancel</a>
                    <button type="submit" class="btn btn-gold px-4" id="submitLoanBtn">
                        <i class="bi bi-send-check me-1"></i> Submit Loan Application
                    </button>
                </div>
            </form>
        </div>
    </div>

    <!-- Live Loan & Simple Interest Calculator -->
    <div class="col-lg-4">
        <div class="stat-card navy-accent p-4 sticky-top" style="top: 90px;">
            <h6 class="text-warning text-uppercase fw-bold mb-3">
                <i class="bi bi-calculator-fill me-2"></i>Underwriting &amp; Interest Summary
            </h6>

            <div class="d-flex justify-content-between small mb-2">
                <span class="opacity-75">Selected Gold Value</span>
                <span class="fw-bold" id="sumGoldValue">₹0.00</span>
            </div>
            <div class="d-flex justify-content-between small mb-3 pb-2 border-bottom border-secondary border-opacity-25">
                <span class="opacity-75">Eligible Limit (<c:out value="${ltvPercentage}" />% LTV)</span>
                <span class="fw-bold text-warning" id="sumEligible">₹0.00</span>
            </div>

            <div class="d-flex justify-content-between small mb-2">
                <span class="opacity-75">Requested Principal (P)</span>
                <span class="fw-semibold" id="sumPrincipal">₹0.00</span>
            </div>
            <div class="d-flex justify-content-between small mb-2">
                <span class="opacity-75">Annual Rate (R)</span>
                <span class="fw-semibold" id="sumRate">0.00%</span>
            </div>
            <div class="d-flex justify-content-between small mb-2">
                <span class="opacity-75">Duration (T)</span>
                <span class="fw-semibold" id="sumDuration">12 Months</span>
            </div>
            <div class="d-flex justify-content-between small mb-3">
                <span class="opacity-75">Simple Interest = (P×R×T)/100</span>
                <span class="fw-bold text-info" id="sumInterest">₹0.00</span>
            </div>

            <div class="p-3 rounded-3" style="background: rgba(212, 175, 55, 0.16); border: 1px solid rgba(212, 175, 55, 0.45);">
                <div class="small text-warning text-uppercase fw-semibold">Total Payable Amount</div>
                <div class="fs-3 fw-bold text-white mt-1" id="sumPayable">₹0.00</div>
            </div>
        </div>
    </div>
</div>

<script>
    (function () {
        const ctxPath = "${pageContext.request.contextPath}";
        const ltvPct = parseFloat("${ltvPercentage}") || 75.00;
        const customerSelect = document.getElementById("customerId");
        const container = document.getElementById("goldItemsContainer");
        const principalEl = document.getElementById("principalAmount");
        const rateEl = document.getElementById("interestRate");
        const monthsEl = document.getElementById("durationMonths");
        const ltvErrEl = document.getElementById("ltvErrorMsg");

        let currentEligible = 0;

        function recalculate() {
            let totalGold = 0;
            container.querySelectorAll("input.gold-checkbox:checked").forEach(function (cb) {
                totalGold += parseFloat(cb.getAttribute("data-value")) || 0;
            });

            currentEligible = totalGold * (ltvPct / 100);
            const principal = parseFloat(principalEl.value) || 0;
            const rate = parseFloat(rateEl.value) || 0;
            const months = parseInt(monthsEl.value, 10) || 0;

            const interest = (principal * rate * (months / 12)) / 100;
            const payable = principal + interest;

            document.getElementById("sumGoldValue").textContent = window.formatINR(totalGold);
            document.getElementById("sumEligible").textContent = window.formatINR(currentEligible);
            document.getElementById("sumPrincipal").textContent = window.formatINR(principal);
            document.getElementById("sumRate").textContent = rate.toFixed(2) + "%";
            document.getElementById("sumDuration").textContent = months + " Month(s)";
            document.getElementById("sumInterest").textContent = window.formatINR(interest);
            document.getElementById("sumPayable").textContent = window.formatINR(payable);

            if (principal > currentEligible + 0.001) {
                ltvErrEl.classList.remove("d-none");
                principalEl.setCustomValidity("Exceeds eligible LTV limit");
            } else {
                ltvErrEl.classList.add("d-none");
                principalEl.setCustomValidity("");
            }
        }

        function loadCustomerGold(customerId) {
            if (!customerId) {
                container.innerHTML = '<div class="text-muted small">Select a customer above to load available pledged gold items.</div>';
                recalculate();
                return;
            }
            container.innerHTML = '<div class="text-muted small"><span class="spinner-border spinner-border-sm me-2"></span>Loading available gold items...</div>';
            fetch(ctxPath + "/gold?action=availableByCustomer&customerId=" + encodeURIComponent(customerId), {
                headers: { "X-Requested-With": "XMLHttpRequest" }
            })
            .then(function (res) { return res.json(); })
            .then(function (items) {
                if (!items || items.length === 0) {
                    container.innerHTML = '<div class="alert alert-warning mb-0 small">No AVAILABLE gold items found for this customer. <a href="' + ctxPath + '/gold?action=new&customerId=' + customerId + '" class="fw-bold">Add Gold Pledge first</a>.</div>';
                    recalculate();
                    return;
                }
                let html = '<div class="list-group">';
                items.forEach(function (g) {
                    html += '<label class="list-group-item list-group-item-action d-flex justify-content-between align-items-center gap-2">' +
                            '  <div class="form-check m-0">' +
                            '    <input class="form-check-input gold-checkbox" type="checkbox" name="goldIds" value="' + g.goldId + '" data-value="' + g.estimatedValue + '" checked>' +
                            '    <span class="fw-semibold ms-1">' + g.goldCode + ' - ' + g.itemType + '</span>' +
                            '    <div class="small text-muted ms-4">' + g.description + ' (' + g.netWeight + 'g, ' + g.purityCarats + 'K)</div>' +
                            '  </div>' +
                            '  <span class="fw-bold text-dark">' + window.formatINR(g.estimatedValue) + '</span>' +
                            '</label>';
                });
                html += '</div>';
                container.innerHTML = html;
                container.querySelectorAll("input.gold-checkbox").forEach(function (cb) {
                    cb.addEventListener("change", recalculate);
                });
                recalculate();
            })
            .catch(function () {
                container.innerHTML = '<div class="text-danger small">Failed to load gold items.</div>';
            });
        }

        customerSelect.addEventListener("change", function () {
            loadCustomerGold(customerSelect.value);
        });

        document.querySelectorAll(".calc-loan").forEach(function (el) {
            el.addEventListener("input", recalculate);
        });

        if (customerSelect.value) {
            loadCustomerGold(customerSelect.value);
        }
    })();
</script>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
