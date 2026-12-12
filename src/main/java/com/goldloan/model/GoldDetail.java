package com.goldloan.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class GoldDetail {
    private int goldId;
    private String goldCode;
    private int customerId;
    private String customerCode;
    private String customerName;
    private String itemType;
    private String description;
    private BigDecimal grossWeight;
    private BigDecimal netWeight;
    private int purityCarats;
    private BigDecimal purityPercentage;
    private BigDecimal marketPricePerGram;
    private BigDecimal estimatedValue;
    private Date pledgeDate;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public int getGoldId() { return goldId; }
    public void setGoldId(int goldId) { this.goldId = goldId; }

    public String getGoldCode() { return goldCode; }
    public void setGoldCode(String goldCode) { this.goldCode = goldCode; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getGrossWeight() { return grossWeight; }
    public void setGrossWeight(BigDecimal grossWeight) { this.grossWeight = grossWeight; }

    public BigDecimal getNetWeight() { return netWeight; }
    public void setNetWeight(BigDecimal netWeight) { this.netWeight = netWeight; }

    public int getPurityCarats() { return purityCarats; }
    public void setPurityCarats(int purityCarats) { this.purityCarats = purityCarats; }

    public BigDecimal getPurityPercentage() { return purityPercentage; }
    public void setPurityPercentage(BigDecimal purityPercentage) { this.purityPercentage = purityPercentage; }

    public BigDecimal getMarketPricePerGram() { return marketPricePerGram; }
    public void setMarketPricePerGram(BigDecimal marketPricePerGram) { this.marketPricePerGram = marketPricePerGram; }

    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }

    public Date getPledgeDate() { return pledgeDate; }
    public void setPledgeDate(Date pledgeDate) { this.pledgeDate = pledgeDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
