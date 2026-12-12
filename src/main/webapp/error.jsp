<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Request Notice | AurumVault</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/banking-theme.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center justify-content-center min-vh-100 p-3">
    <div class="bank-card p-5 text-center" style="max-width: 500px;">
        <div class="text-warning mb-3"><i class="bi bi-shield-exclamation" style="font-size: 3rem;"></i></div>
        <h4 class="fw-bold mb-2">Unable to Complete Request</h4>
        <p class="text-muted mb-4">
            The requested page could not be processed (HTTP Status:
            <strong><c:out value="${requestScope['jakarta.servlet.error.status_code'] != null ? requestScope['jakarta.servlet.error.status_code'] : 'Notice'}" /></strong>).
            Please return to your dashboard.
        </p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-navy px-4">
            <i class="bi bi-house-door me-1"></i> Return to Dashboard
        </a>
    </div>
</body>
</html>
