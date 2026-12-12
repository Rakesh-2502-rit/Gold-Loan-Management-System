<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Sign In | AurumVault Gold Loan Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/banking-theme.css" rel="stylesheet">
</head>
<body class="login-page">
<div class="login-card row g-0">
    <div class="col-lg-5 login-brand-panel d-flex flex-column justify-content-between">
        <div>
            <div class="d-flex align-items-center gap-3 mb-4">
                <img src="${pageContext.request.contextPath}/images/vault-crest.svg" alt="AurumVault Crest" width="54" height="54">
                <div>
                    <h4 class="mb-0 fw-bold text-white">AurumVault</h4>
                    <small class="text-warning text-uppercase fw-semibold" style="letter-spacing: 1.5px;">Gold Loan Core</small>
                </div>
            </div>
            <h3 class="fw-bold mb-3">Enterprise Gold Collateral &amp; Lending Portal</h3>
            <p class="text-light opacity-75 mb-4">
                Real-time gold valuation, automated Loan-to-Value underwriting, simple interest ledgers, and atomic repayment settlement.
            </p>
            <div class="d-flex flex-column gap-2 small text-light opacity-75">
                <div><i class="bi bi-shield-lock text-warning me-2"></i> BCrypt Credential Protection &amp; Session Guard</div>
                <div><i class="bi bi-database-check text-warning me-2"></i> Transactional MySQL Financial Ledger</div>
                <div><i class="bi bi-printer text-warning me-2"></i> Instant Sanction &amp; Payment Receipts</div>
            </div>
        </div>
        <div class="pt-4 mt-4 border-top border-secondary border-opacity-25 small text-light opacity-50">
            Authorized Branch Officers Only
        </div>
    </div>

    <div class="col-lg-7 p-4 p-md-5 d-flex flex-column justify-content-center">
        <div class="mb-4">
            <h4 class="fw-bold text-dark mb-1">Administrator Sign In</h4>
            <p class="text-muted mb-0">Enter your branch credentials to access the banking console.</p>
        </div>

        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger d-flex align-items-center gap-2" role="alert">
                <i class="bi bi-exclamation-octagon-fill"></i>
                <div><c:out value="${errorMessage}" /></div>
            </div>
        </c:if>
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success d-flex align-items-center gap-2" role="alert">
                <i class="bi bi-check-circle-fill"></i>
                <div><c:out value="${successMessage}" /></div>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" class="needs-validation" novalidate>
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <div class="mb-3">
                <label for="username" class="form-label fw-semibold">Username</label>
                <div class="input-group input-group-lg">
                    <span class="input-group-text bg-light"><i class="bi bi-person-badge text-secondary"></i></span>
                    <input type="text" class="form-control" id="username" name="username"
                           value="<c:out value='${enteredUsername}' />" placeholder="Enter admin username" required autofocus>
                    <div class="invalid-feedback">Please enter your username.</div>
                </div>
            </div>

            <div class="mb-4">
                <label for="password" class="form-label fw-semibold">Password</label>
                <div class="input-group input-group-lg">
                    <span class="input-group-text bg-light"><i class="bi bi-key text-secondary"></i></span>
                    <input type="password" class="form-control" id="password" name="password"
                           placeholder="Enter password" required>
                    <button class="btn btn-outline-secondary" type="button" id="togglePwdBtn" title="Show/Hide Password">
                        <i class="bi bi-eye"></i>
                    </button>
                    <div class="invalid-feedback">Please enter your password.</div>
                </div>
            </div>

            <button type="submit" class="btn btn-navy btn-lg w-100 d-flex align-items-center justify-content-center gap-2">
                <i class="bi bi-box-arrow-in-right"></i> Sign In to Console
            </button>
        </form>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    const pwdInput = document.getElementById("password");
    const toggleBtn = document.getElementById("togglePwdBtn");
    if (toggleBtn && pwdInput) {
        toggleBtn.addEventListener("click", function () {
            const isPwd = pwdInput.type === "password";
            pwdInput.type = isPwd ? "text" : "password";
            toggleBtn.innerHTML = isPwd ? '<i class="bi bi-eye-slash"></i>' : '<i class="bi bi-eye"></i>';
        });
    }
    document.querySelectorAll("form.needs-validation").forEach(function (f) {
        f.addEventListener("submit", function (e) {
            if (!f.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
            }
            f.classList.add("was-validated");
        });
    });
</script>
</body>
</html>
