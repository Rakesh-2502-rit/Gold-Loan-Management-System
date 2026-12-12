package com.goldloan.filter;

import com.goldloan.util.AppConfig;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.SessionCookieConfig;
import jakarta.servlet.annotation.WebListener;

/**
 * Applies production HTTPS secure cookie settings when COOKIE_SECURE=true.
 */
@WebListener
public class SecurityConfigListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        if (AppConfig.isCookieSecure()) {
            SessionCookieConfig cookieConfig = sce.getServletContext().getSessionCookieConfig();
            cookieConfig.setHttpOnly(true);
            cookieConfig.setSecure(true);
        }
    }
}
