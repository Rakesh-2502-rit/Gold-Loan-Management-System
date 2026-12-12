package com.goldloan.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Pure BigDecimal gold valuation calculator based on carat purity.
 */
public class GoldValuationService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWENTY_FOUR = new BigDecimal("24");

    private static final Map<Integer, BigDecimal> STANDARD_PURITY = Map.of(
        24, new BigDecimal("100.00"),
        22, new BigDecimal("91.67"),
        20, new BigDecimal("83.33"),
        18, new BigDecimal("75.00"),
        16, new BigDecimal("66.67"),
        14, new BigDecimal("58.33")
    );

    public BigDecimal getPurityPercentage(int carats) {
        if (carats < 1 || carats > 24) {
            throw new IllegalArgumentException("Purity in carats must be between 1 and 24.");
        }
        BigDecimal standard = STANDARD_PURITY.get(carats);
        if (standard != null) {
            return standard;
        }
        return BigDecimal.valueOf(carats)
            .multiply(HUNDRED)
            .divide(TWENTY_FOUR, 2, RoundingMode.HALF_UP);
    }

    /**
     * Gold Value = Net Weight * Market Price Per Gram * (Purity Percentage / 100)
     */
    public BigDecimal calculateEstimatedValue(BigDecimal netWeight, BigDecimal marketPricePerGram, int carats) {
        if (netWeight == null || netWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Net weight must be greater than zero.");
        }
        if (marketPricePerGram == null || marketPricePerGram.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Market price per gram must be greater than zero.");
        }
        BigDecimal purityPct = getPurityPercentage(carats);
        BigDecimal purityRatio = purityPct.divide(HUNDRED, 6, RoundingMode.HALF_UP);
        return netWeight.multiply(marketPricePerGram)
            .multiply(purityRatio)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
