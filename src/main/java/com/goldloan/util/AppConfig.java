package com.goldloan.util;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Loads application configuration from environment variables first,
 * falling back to application.properties on the classpath.
 * Supports both cloud MySQL env vars (DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD)
 * and local GOLDLOAN_DB_* variables.
 */
public final class AppConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load application.properties: " + e.getMessage());
        }
    }

    private AppConfig() {
    }

    private static String getConfig(String envKey, String propKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(propKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String propVal = PROPS.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static String getDbUrl() {
        String explicitUrl = getConfig("GOLDLOAN_DB_URL", "db.url", null);
        if (explicitUrl != null) {
            return explicitUrl;
        }
        String host = System.getenv("DB_HOST");
        if (host != null && !host.isBlank()) {
            String port = getConfig("DB_PORT", "db.port", "3306");
            String dbName = getConfig("DB_NAME", "db.name", "gold_loan_db");
            String sslMode = getConfig("DB_SSL_MODE", "db.sslMode", "PREFERRED");
            return String.format(
                "jdbc:mysql://%s:%s/%s?sslMode=%s&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8",
                host.trim(), port, dbName, sslMode
            );
        }
        return "jdbc:mysql://localhost:3306/gold_loan_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    }

    public static String getDbUser() {
        String cloudUser = System.getenv("DB_USERNAME");
        if (cloudUser != null && !cloudUser.isBlank()) {
            return cloudUser.trim();
        }
        return getConfig("GOLDLOAN_DB_USER", "db.username", "root");
    }

    public static String getDbPassword() {
        String cloudPwd = System.getenv("DB_PASSWORD");
        if (cloudPwd != null && !cloudPwd.isBlank()) {
            return cloudPwd;
        }
        return getConfig("GOLDLOAN_DB_PASSWORD", "db.password", "");
    }

    public static BigDecimal getDefaultLtvPercentage() {
        String val = getConfig("GOLDLOAN_LTV_PERCENTAGE", "loan.ltv.percentage", "75.00");
        try {
            BigDecimal ltv = new BigDecimal(val);
            if (ltv.compareTo(BigDecimal.ZERO) > 0 && ltv.compareTo(new BigDecimal("100")) <= 0) {
                return ltv;
            }
        } catch (NumberFormatException ignored) {
        }
        return new BigDecimal("75.00");
    }

    public static BigDecimal getDefaultInterestRate() {
        String val = getConfig("GOLDLOAN_DEFAULT_INTEREST_RATE", "loan.default.interest.rate", "10.50");
        try {
            BigDecimal rate = new BigDecimal(val);
            if (rate.compareTo(BigDecimal.ZERO) >= 0) {
                return rate;
            }
        } catch (NumberFormatException ignored) {
        }
        return new BigDecimal("10.50");
    }

    public static List<String> getAllowedOrigins() {
        String raw = getConfig("ALLOWED_ORIGINS", "cors.allowedOrigins", "");
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());
    }

    public static boolean isCookieSecure() {
        String val = getConfig("COOKIE_SECURE", "security.cookieSecure", "false");
        return "true".equalsIgnoreCase(val);
    }
}
