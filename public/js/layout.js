(function (window) {
    "use strict";

    window.renderBankingShell = function (opts) {
        const admin = window.GoldVaultStore.getAdminSession();
        if (!admin) {
            window.location.href = "/login.html?error=unauthorized";
            return null;
        }

        const active = opts.activeNav || "dashboard";
        const heading = opts.heading || "Gold Loan Core Banking";
        const subheading = opts.subheading || "Secured Gold Collateral & Lending Operations";
        const initial = (admin.fullName || "A").charAt(0).toUpperCase();

        const shell = document.getElementById("appShell");
        if (!shell) return admin;

        shell.innerHTML = `
<div class="loading-overlay" id="loadingOverlay">
    <div class="text-center text-white">
        <div class="spinner-border text-warning mb-2" role="status" style="width: 3rem; height: 3rem;"></div>
        <div class="fw-semibold">Processing Request...</div>
    </div>
</div>
<div class="sidebar-backdrop" id="sidebarBackdrop"></div>
<div class="app-wrapper">
    <aside class="sidebar no-print" id="sidebar">
        <div class="sidebar-brand">
            <div class="brand-logo"><i class="bi bi-gem"></i></div>
            <div class="brand-text">
                <h5>AurumVault</h5>
                <span>Gold Loan Core</span>
            </div>
        </div>
        <nav class="sidebar-nav">
            <div class="nav-section-title">Overview</div>
            <a class="nav-link ${active === 'dashboard' ? 'active' : ''}" href="/dashboard.html">
                <i class="bi bi-speedometer2"></i><span class="nav-label">Dashboard</span>
            </a>
            <div class="nav-section-title">Operations</div>
            <a class="nav-link ${active === 'customers' ? 'active' : ''}" href="/customers.html">
                <i class="bi bi-people"></i><span class="nav-label">Customers</span>
            </a>
            <a class="nav-link ${active === 'gold' ? 'active' : ''}" href="/gold.html">
                <i class="bi bi-award"></i><span class="nav-label">Gold Vault</span>
            </a>
            <a class="nav-link ${active === 'loans' ? 'active' : ''}" href="/loans.html">
                <i class="bi bi-bank"></i><span class="nav-label">Gold Loans</span>
            </a>
            <a class="nav-link ${active === 'repayments' ? 'active' : ''}" href="/repayments.html">
                <i class="bi bi-cash-coin"></i><span class="nav-label">Repayments</span>
            </a>
            <div class="nav-section-title">Analytics</div>
            <a class="nav-link ${active === 'reports' ? 'active' : ''}" href="/reports.html">
                <i class="bi bi-file-earmark-bar-graph"></i><span class="nav-label">Reports &amp; Exports</span>
            </a>
        </nav>
        <div class="sidebar-footer">
            <button type="button" id="logoutBtn" class="btn btn-outline-warning btn-sm w-100 d-flex align-items-center justify-content-center gap-2">
                <i class="bi bi-box-arrow-right"></i>
                <span class="sidebar-footer-text">Sign Out</span>
            </button>
        </div>
    </aside>

    <div class="main-content" id="mainContent">
        <header class="topbar no-print">
            <div class="d-flex align-items-center gap-3">
                <button type="button" class="sidebar-toggle-btn" id="sidebarToggle" title="Toggle navigation">
                    <i class="bi bi-list fs-5"></i>
                </button>
                <div>
                    <h6 class="mb-0 fw-bold text-dark">${escapeHtml(heading)}</h6>
                    <small class="text-muted d-none d-sm-inline">${escapeHtml(subheading)}</small>
                </div>
            </div>
            <div class="d-flex align-items-center gap-3">
                <a href="/loans.html?action=new" class="btn btn-gold btn-sm d-none d-md-inline-flex align-items-center gap-1">
                    <i class="bi bi-plus-circle"></i> New Loan
                </a>
                <div class="admin-chip">
                    <div class="admin-avatar">${escapeHtml(initial)}</div>
                    <div class="d-none d-sm-block lh-sm">
                        <div class="fw-semibold small text-dark">${escapeHtml(admin.fullName)}</div>
                        <div class="text-muted" style="font-size: 0.7rem;">${escapeHtml(admin.role)}</div>
                    </div>
                </div>
            </div>
        </header>
        <main class="page-body">
            <div id="flashContainer" class="no-print"></div>
            <div id="pageContent"></div>
        </main>
    </div>
</div>`;

        const sidebar = document.getElementById("sidebar");
        const mainContent = document.getElementById("mainContent");
        const toggleBtn = document.getElementById("sidebarToggle");
        const backdrop = document.getElementById("sidebarBackdrop");

        toggleBtn.addEventListener("click", function () {
            if (window.innerWidth < 992) {
                sidebar.classList.toggle("mobile-open");
                backdrop.classList.toggle("show");
            } else {
                sidebar.classList.toggle("collapsed");
                mainContent.classList.toggle("expanded");
            }
        });
        backdrop.addEventListener("click", function () {
            sidebar.classList.remove("mobile-open");
            backdrop.classList.remove("show");
        });
        document.getElementById("logoutBtn").addEventListener("click", function () {
            window.GoldVaultStore.logout();
            window.location.href = "/login.html?status=logout";
        });

        return admin;
    };

    window.showAlert = function (type, message) {
        const container = document.getElementById("flashContainer");
        if (!container) return;
        const icon = type === "success" ? "bi-check-circle-fill" : "bi-exclamation-triangle-fill";
        const cls = type === "success" ? "alert-success" : "alert-danger";
        container.innerHTML = `
            <div class="alert ${cls} alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
                <i class="bi ${icon} fs-5"></i>
                <div>${escapeHtml(message)}</div>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>`;
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    window.escapeHtml = function (str) {
        if (str === null || str === undefined) return "";
        return String(str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    };

    window.formatINR = function (amount) {
        const num = Number(amount) || 0;
        return "₹" + num.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    };
})(window);
