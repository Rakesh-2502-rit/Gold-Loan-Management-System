package com.goldloan.service;

import com.goldloan.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BusinessLogicTest {

    @Test
    void testGoldValuationCaratPurity() {
        GoldValuationService svc = new GoldValuationService();
        assertEquals(new BigDecimal("100.00"), svc.getPurityPercentage(24));
        assertEquals(new BigDecimal("91.67"), svc.getPurityPercentage(22));
        assertEquals(new BigDecimal("75.00"), svc.getPurityPercentage(18));

        // 40.000g * 7600.00 * 91.67% = 278676.80
        BigDecimal value = svc.calculateEstimatedValue(
            new BigDecimal("40.000"),
            new BigDecimal("7600.00"),
            22
        );
        assertEquals(new BigDecimal("278676.80"), value);
    }

    @Test
    void testLoanSimpleInterestAndEligibleAmount() {
        LoanService svc = new LoanService();
        BigDecimal eligible = svc.calculateEligibleAmount(new BigDecimal("400000.00"), new BigDecimal("75.00"));
        assertEquals(new BigDecimal("300000.00"), eligible);

        // Simple Interest = 300000 * 10.50 * (12/12) / 100 = 31500.00
        BigDecimal interest = svc.calculateSimpleInterest(new BigDecimal("300000.00"), new BigDecimal("10.50"), 12);
        assertEquals(new BigDecimal("31500.00"), interest);

        // 6 months: 140000 * 11.00 * (6/12) / 100 = 7700.00
        BigDecimal sixMonthInterest = svc.calculateSimpleInterest(new BigDecimal("140000.00"), new BigDecimal("11.00"), 6);
        assertEquals(new BigDecimal("7700.00"), sixMonthInterest);
    }

    @Test
    void testBCryptPasswordHashing() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPass", hash));
    }
}
