<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${formMode == 'edit'}" />
<c:set var="pageTitle" value="${isEdit ? 'Edit Gold Item' : 'Add Gold Pledge'} | AurumVault" />
<c:set var="pageHeading" value="${isEdit ? 'Update Gold Valuation' : 'Register Pledged Gold Item'}" />
<c:set var="pageSubheading" value="Automated purity &amp; market valuation: Net Weight × Market Price × Purity %" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="bank-card p-4">
            <div class="d-flex justify-content-between align-items-center pb-3 mb-4 border-bottom">
                <h5 class="fw-bold mb-0">
                    <i class="bi bi-award-fill text-warning me-2"></i>
                    <c:out value="${isEdit ? 'Edit Item: '.concat(gold.goldCode) : 'Gold Ornament Appraisal'}" />
                </h5>
                <a href="${pageContext.request.contextPath}/gold" class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left me-1"></i> Back to Vault
                </a>
            </div>

            <form action="${pageContext.request.contextPath}/gold" method="post" class="needs-validation show-loader" novalidate>
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="goldId" value="${gold.goldId}">
                </c:if>

                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="customerId" class="form-label fw-semibold">Customer <span class="text-danger">*</span></label>
                        <c:choose>
                            <c:when test="${isEdit}">
                                <input type="text" class="form-control bg-light" value="<c:out value='${gold.customerCode} - ${gold.customerName}' />" readonly>
                            </c:when>
                            <c:otherwise>
                                <select class="form-select" id="customerId" name="customerId" required>
                                    <option value="">Select customer...</option>
                                    <c:forEach var="cust" items="${customers}">
                                        <option value="${cust.customerId}"
                                            ${(gold.customerId == cust.customerId || selectedCustomerId == cust.customerId) ? 'selected' : ''}>
                                            <c:out value="${cust.customerCode} - ${cust.fullName} (${cust.phone})" />
                                        </option>
                                    </c:forEach>
                                </select>
                            </c:otherwise>
                        </c:choose>
                        <div class="invalid-feedback">Please select the customer pledging this gold.</div>
                    </div>

                    <div class="col-md-6">
                        <label for="itemType" class="form-label fw-semibold">Gold Item Type <span class="text-danger">*</span></label>
                        <select class="form-select" id="itemType" name="itemType" required>
                            <option value="">Choose item type...</option>
                            <option value="Necklace" ${gold.itemType == 'Necklace' ? 'selected' : ''}>Necklace</option>
                            <option value="Chain" ${gold.itemType == 'Chain' ? 'selected' : ''}>Chain</option>
                            <option value="Bangles" ${gold.itemType == 'Bangles' ? 'selected' : ''}>Bangles</option>
                            <option value="Ring" ${gold.itemType == 'Ring' ? 'selected' : ''}>Ring</option>
                            <option value="Bracelet" ${gold.itemType == 'Bracelet' ? 'selected' : ''}>Bracelet</option>
                            <option value="Earrings" ${gold.itemType == 'Earrings' ? 'selected' : ''}>Earrings</option>
                            <option value="Bridal Set" ${gold.itemType == 'Bridal Set' ? 'selected' : ''}>Bridal Set</option>
                            <option value="Gold Coin" ${gold.itemType == 'Gold Coin' ? 'selected' : ''}>Gold Coin / Bar</option>
                        </select>
                        <div class="invalid-feedback">Select gold item type.</div>
                    </div>

                    <div class="col-12">
                        <label for="description" class="form-label fw-semibold">Gold Description &amp; Hallmark Notes <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="description" name="description"
                               value="<c:out value='${gold.description}' />"
                               placeholder="e.g., 22K BIS Hallmarked Rope Gold Chain with clasp" minlength="3" maxlength="255" required>
                    </div>

                    <div class="col-md-4">
                        <label for="grossWeight" class="form-label fw-semibold">Gross Weight (g) <span class="text-danger">*</span></label>
                        <input type="number" step="0.001" min="0.001" class="form-control calc-input" id="grossWeight" name="grossWeight"
                               value="<c:out value='${gold.grossWeight}' />" required>
                    </div>

                    <div class="col-md-4">
                        <label for="netWeight" class="form-label fw-semibold">Net Gold Weight (g) <span class="text-danger">*</span></label>
                        <input type="number" step="0.001" min="0.001" class="form-control calc-input" id="netWeight" name="netWeight"
                               value="<c:out value='${gold.netWeight}' />" required>
                        <div class="form-text">Must not exceed gross weight.</div>
                    </div>

                    <div class="col-md-4">
                        <label for="purityCarats" class="form-label fw-semibold">Purity (Carats) <span class="text-danger">*</span></label>
                        <select class="form-select calc-input" id="purityCarats" name="purityCarats" required>
                            <option value="24" ${gold.purityCarats == 24 ? 'selected' : ''}>24K (100.00% Pure)</option>
                            <option value="22" ${gold == null || gold.purityCarats == 0 || gold.purityCarats == 22 ? 'selected' : ''}>22K (91.67% Standard)</option>
                            <option value="20" ${gold.purityCarats == 20 ? 'selected' : ''}>20K (83.33%)</option>
                            <option value="18" ${gold.purityCarats == 18 ? 'selected' : ''}>18K (75.00%)</option>
                            <option value="16" ${gold.purityCarats == 16 ? 'selected' : ''}>16K (66.67%)</option>
                            <option value="14" ${gold.purityCarats == 14 ? 'selected' : ''}>14K (58.33%)</option>
                        </select>
                    </div>

                    <div class="col-md-6">
                        <label for="marketPricePerGram" class="form-label fw-semibold">Market Price Per Gram (₹ for 24K) <span class="text-danger">*</span></label>
                        <input type="number" step="0.01" min="1" class="form-control calc-input" id="marketPricePerGram" name="marketPricePerGram"
                               value="<c:out value='${gold.marketPricePerGram != null ? gold.marketPricePerGram : "7800.00"}' />" required>
                    </div>

                    <div class="col-md-6">
                        <label for="pledgeDate" class="form-label fw-semibold">Pledge Date <span class="text-danger">*</span></label>
                        <input type="date" class="form-control" id="pledgeDate" name="pledgeDate"
                               value="<c:out value='${gold.pledgeDate != null ? gold.pledgeDate : today}' />" required>
                    </div>
                </div>

                <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
                    <a href="${pageContext.request.contextPath}/gold" class="btn btn-outline-secondary px-4">Cancel</a>
                    <button type="submit" class="btn btn-navy px-4">
                        <i class="bi bi-check2-circle me-1"></i>
                        <c:out value="${isEdit ? 'Update Appraisal' : 'Save Gold Pledge'}" />
                    </button>
                </div>
            </form>
        </div>
    </div>

    <!-- Live Valuation Preview Card -->
    <div class="col-lg-4">
        <div class="stat-card navy-accent p-4 h-100">
            <h6 class="text-warning text-uppercase fw-bold mb-3">
                <i class="bi bi-calculator me-2"></i>Live Gold Valuation
            </h6>
            <p class="small opacity-75 mb-3">
                Formula: <code>Net Weight × Market Price × Purity %</code>
            </p>
            <div class="border-top border-secondary border-opacity-25 pt-3 mb-2 d-flex justify-content-between small">
                <span class="opacity-75">Net Weight</span>
                <span class="fw-semibold" id="previewNetWt">0.000 g</span>
            </div>
            <div class="mb-2 d-flex justify-content-between small">
                <span class="opacity-75">Carat Purity</span>
                <span class="fw-semibold" id="previewPurity">91.67%</span>
            </div>
            <div class="mb-3 d-flex justify-content-between small">
                <span class="opacity-75">Market Rate / g</span>
                <span class="fw-semibold" id="previewRate">₹0.00</span>
            </div>
            <div class="p-3 rounded-3" style="background: rgba(212, 175, 55, 0.14); border: 1px solid rgba(212, 175, 55, 0.4);">
                <div class="small text-warning text-uppercase fw-semibold">Estimated Gold Value</div>
                <div class="fs-3 fw-bold text-white mt-1" id="previewValue">₹0.00</div>
            </div>
            <div class="mt-3 small opacity-75">
                <i class="bi bi-info-circle me-1"></i> Final valuation is verified and calculated server-side using <code>BigDecimal</code>.
            </div>
        </div>
    </div>
</div>

<script>
    (function () {
        const purityMap = { 24: 100.00, 22: 91.67, 20: 83.33, 18: 75.00, 16: 66.67, 14: 58.33 };
        const netEl = document.getElementById("netWeight");
        const grossEl = document.getElementById("grossWeight");
        const caratEl = document.getElementById("purityCarats");
        const priceEl = document.getElementById("marketPricePerGram");

        function updatePreview() {
            const net = parseFloat(netEl.value) || 0;
            const gross = parseFloat(grossEl.value) || 0;
            if (gross > 0 && net > gross) {
                netEl.setCustomValidity("Net weight cannot exceed gross weight");
            } else {
                netEl.setCustomValidity("");
            }
            const carats = parseInt(caratEl.value, 10) || 22;
            const purity = purityMap[carats] || ((carats / 24) * 100);
            const price = parseFloat(priceEl.value) || 0;
            const est = net * price * (purity / 100);

            document.getElementById("previewNetWt").textContent = net.toFixed(3) + " g";
            document.getElementById("previewPurity").textContent = purity.toFixed(2) + "% (" + carats + "K)";
            document.getElementById("previewRate").textContent = window.formatINR(price);
            document.getElementById("previewValue").textContent = window.formatINR(est);
        }

        document.querySelectorAll(".calc-input").forEach(function (el) {
            el.addEventListener("input", updatePreview);
            el.addEventListener("change", updatePreview);
        });
        updatePreview();
    })();
</script>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
