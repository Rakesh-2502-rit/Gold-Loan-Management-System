<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${formMode == 'edit'}" />
<c:set var="pageTitle" value="${isEdit ? 'Edit Customer' : 'Register Customer'} | AurumVault" />
<c:set var="pageHeading" value="${isEdit ? 'Update Customer Profile' : 'New Customer Registration'}" />
<c:set var="pageSubheading" value="KYC verified borrower details (only masked/reference ID stored)" />
<%@ include file="/WEB-INF/jspf/layout-top.jspf" %>

<div class="row justify-content-center">
    <div class="col-lg-9">
        <div class="bank-card p-4">
            <div class="d-flex justify-content-between align-items-center pb-3 mb-4 border-bottom">
                <h5 class="fw-bold mb-0">
                    <i class="bi bi-person-vcard text-warning me-2"></i>
                    <c:out value="${isEdit ? 'Edit Customer: '.concat(customer.customerCode) : 'Customer KYC Onboarding'}" />
                </h5>
                <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left me-1"></i> Back to List
                </a>
            </div>

            <form action="${pageContext.request.contextPath}/customers" method="post" class="needs-validation show-loader" novalidate>
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="customerId" value="${customer.customerId}">
                </c:if>

                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="fullName" class="form-label fw-semibold">Full Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="<c:out value='${customer.fullName}' />" minlength="2" maxlength="120" required>
                        <div class="invalid-feedback">Enter customer's full legal name (min 2 chars).</div>
                    </div>

                    <div class="col-md-3">
                        <label for="dateOfBirth" class="form-label fw-semibold">Date of Birth <span class="text-danger">*</span></label>
                        <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth"
                               value="<c:out value='${customer.dateOfBirth}' />" required>
                        <div class="invalid-feedback">Customer must be at least 18 years old.</div>
                    </div>

                    <div class="col-md-3">
                        <label for="gender" class="form-label fw-semibold">Gender <span class="text-danger">*</span></label>
                        <select class="form-select" id="gender" name="gender" required>
                            <option value="">Select...</option>
                            <option value="MALE" ${customer.gender == 'MALE' ? 'selected' : ''}>Male</option>
                            <option value="FEMALE" ${customer.gender == 'FEMALE' ? 'selected' : ''}>Female</option>
                            <option value="OTHER" ${customer.gender == 'OTHER' ? 'selected' : ''}>Other</option>
                        </select>
                        <div class="invalid-feedback">Select gender.</div>
                    </div>

                    <div class="col-md-6">
                        <label for="phone" class="form-label fw-semibold">Phone Number <span class="text-danger">*</span></label>
                        <input type="tel" class="form-control" id="phone" name="phone"
                               value="<c:out value='${customer.phone}' />" pattern="^[6-9][0-9]{9}$"
                               placeholder="10-digit mobile (e.g., 9876543210)" required>
                        <div class="invalid-feedback">Enter a valid 10-digit mobile number starting with 6-9.</div>
                    </div>

                    <div class="col-md-6">
                        <label for="email" class="form-label fw-semibold">Email Address</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="<c:out value='${customer.email}' />" placeholder="customer@example.com">
                        <div class="invalid-feedback">Enter a valid email address.</div>
                    </div>

                    <div class="col-md-4">
                        <label for="idProofType" class="form-label fw-semibold">ID Proof Type <span class="text-danger">*</span></label>
                        <select class="form-select" id="idProofType" name="idProofType" required>
                            <option value="AADHAAR" ${customer.idProofType == 'AADHAAR' ? 'selected' : ''}>Aadhaar Reference</option>
                            <option value="PAN" ${customer.idProofType == 'PAN' ? 'selected' : ''}>PAN Reference</option>
                            <option value="PASSPORT" ${customer.idProofType == 'PASSPORT' ? 'selected' : ''}>Passport Reference</option>
                            <option value="VOTER_ID" ${customer.idProofType == 'VOTER_ID' ? 'selected' : ''}>Voter ID Reference</option>
                            <option value="DRIVING_LICENSE" ${customer.idProofType == 'DRIVING_LICENSE' ? 'selected' : ''}>Driving License Ref</option>
                        </select>
                    </div>

                    <div class="col-md-8">
                        <label for="idProofRef" class="form-label fw-semibold">Aadhaar / ID Proof Reference <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="idProofRef" name="idProofRef"
                               value="<c:out value='${customer.idProofRef}' />"
                               placeholder="e.g., AADHAAR-XXXX-4821 (masked reference only)" minlength="4" maxlength="60" required>
                        <div class="form-text">Store only masked reference ID for KYC compliance.</div>
                    </div>

                    <div class="col-12">
                        <label for="address" class="form-label fw-semibold">Residential Address <span class="text-danger">*</span></label>
                        <textarea class="form-control" id="address" name="address" rows="3" minlength="5" maxlength="300" required><c:out value="${customer.address}" /></textarea>
                        <div class="invalid-feedback">Enter complete residential address (min 5 chars).</div>
                    </div>
                </div>

                <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
                    <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline-secondary px-4">Cancel</a>
                    <button type="submit" class="btn btn-navy px-4">
                        <i class="bi bi-check2-circle me-1"></i>
                        <c:out value="${isEdit ? 'Save Changes' : 'Register Customer'}" />
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/layout-bottom.jspf" %>
