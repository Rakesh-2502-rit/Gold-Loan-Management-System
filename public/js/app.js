document.addEventListener("DOMContentLoaded", function () {
    const sidebar = document.getElementById("sidebar");
    const mainContent = document.getElementById("mainContent");
    const toggleBtn = document.getElementById("sidebarToggle");
    const backdrop = document.getElementById("sidebarBackdrop");
    const loadingOverlay = document.getElementById("loadingOverlay");

    if (toggleBtn && sidebar && mainContent) {
        toggleBtn.addEventListener("click", function () {
            if (window.innerWidth < 992) {
                sidebar.classList.toggle("mobile-open");
                if (backdrop) backdrop.classList.toggle("show");
            } else {
                sidebar.classList.toggle("collapsed");
                mainContent.classList.toggle("expanded");
            }
        });
    }

    if (backdrop && sidebar) {
        backdrop.addEventListener("click", function () {
            sidebar.classList.remove("mobile-open");
            backdrop.classList.remove("show");
        });
    }

    // Show loading spinner on standard validated form submissions
    document.querySelectorAll("form.show-loader").forEach(function (form) {
        form.addEventListener("submit", function (e) {
            if (!form.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
                form.classList.add("was-validated");
                return;
            }
            if (loadingOverlay) {
                loadingOverlay.classList.add("show");
            }
        });
    });

    // Bootstrap custom validation
    document.querySelectorAll("form.needs-validation").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
                if (loadingOverlay) {
                    loadingOverlay.classList.remove("show");
                }
            }
            form.classList.add("was-validated");
        }, false);
    });

    // Confirmation dialog wiring
    const confirmModalEl = document.getElementById("globalConfirmModal");
    if (confirmModalEl && typeof bootstrap !== "undefined") {
        const confirmModal = new bootstrap.Modal(confirmModalEl);
        const confirmMessage = document.getElementById("confirmModalMessage");
        const confirmSubmitBtn = document.getElementById("confirmModalBtn");
        let pendingForm = null;

        document.querySelectorAll("[data-confirm-form]").forEach(function (btn) {
            btn.addEventListener("click", function (e) {
                e.preventDefault();
                const formId = btn.getAttribute("data-confirm-form");
                pendingForm = document.getElementById(formId);
                const msg = btn.getAttribute("data-confirm-message") || "Are you sure you want to proceed with this action?";
                if (confirmMessage) confirmMessage.textContent = msg;
                confirmModal.show();
            });
        });

        if (confirmSubmitBtn) {
            confirmSubmitBtn.addEventListener("click", function () {
                if (pendingForm) {
                    confirmModal.hide();
                    if (loadingOverlay) loadingOverlay.classList.add("show");
                    pendingForm.submit();
                }
            });
        }
    }

    // Auto-dismiss alerts after 6 seconds
    setTimeout(function () {
        document.querySelectorAll(".alert.auto-dismiss").forEach(function (alertEl) {
            if (typeof bootstrap !== "undefined") {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alertEl);
                bsAlert.close();
            }
        });
    }, 6000);
});

window.formatINR = function (amount) {
    const num = Number(amount) || 0;
    return "₹" + num.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
};
