package com.goldloan.filter;

import com.goldloan.model.Admin;
import com.goldloan.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/**
 * Protects all administrative pages and servlets, attaches security headers,
 * and enforces CSRF protection on authenticated POST actions.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/",
        "/index.jsp",
        "/login",
        "/login.jsp",
        "/error.jsp",
        "/health"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Security headers
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        if (isPublicResource(path)) {
            if ("/login".equals(path) || "/login.jsp".equals(path)) {
                HttpSession session = request.getSession(true);
                CsrfUtil.ensureToken(session);
            }
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        Admin loggedInAdmin = (session != null) ? (Admin) session.getAttribute("loggedInAdmin") : null;

        if (loggedInAdmin == null) {
            if ("XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With")) || path.startsWith("/api/")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Session expired or unauthorized\"}");
            } else {
                response.sendRedirect(contextPath + "/login?error=unauthorized");
            }
            return;
        }

        // Prevent caching of sensitive banking pages
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        CsrfUtil.ensureToken(session);

        // Enforce CSRF token on all authenticated state-changing POST requests
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            if (!CsrfUtil.isValid(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token. Please refresh and try again.");
                return;
            }
        }

        // Block direct access to internal JSPs outside controller routing if needed,
        // while keeping servlet-forwarded JSP rendering working via RequestDispatcher.
        request.setAttribute("currentAdmin", loggedInAdmin);
        chain.doFilter(request, response);
    }

    private boolean isPublicResource(String path) {
        if (PUBLIC_PATHS.contains(path)) {
            return true;
        }
        return path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/");
    }
}
