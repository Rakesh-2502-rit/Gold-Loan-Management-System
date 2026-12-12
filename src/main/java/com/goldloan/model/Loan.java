package com.goldloan.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Loan {
    private int loanId;
    private String loanNumber;
    private int customerId;
    private String customerCode;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private Integer approvedByAdminId;
    private String approvedByName;
    private BigDecimal totalGoldValue;
    private BigDecimal ltvPercentage;
    private BigDecimal eligibleAmount;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private int durationMonths;
    private BigDecimal interestAmount;
    private BigDecimal totalPayable;
    private BigDecimal amountPaid;
    private BigDecimal outstandingBalance;
    private String status;
    private Date applicationDate;
    private Date approvalDate;
    private Date disbursementDate;
    private Date dueDate;
    private Date closedDate;
    private String remarks;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private List<GoldDetail> goldItems = new ArrayList<>();

    public int getLoanId() { return loanId; }
    public void setLoanId(int loanId) { this.loanId = loanId; }

    public String getLoanNumber() { return loanNumber; }
    public void setLoanNumber(String loanNumber) { this.loanNumber = loanNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public Integer getApprovedByAdminId() { return approvedByAdminId; }
    public void setApprovedByAdminId(Integer approvedByAdminId) { this.approvedByAdminId = approvedByAdminId; }

    public String getApprovedByName() { return approvedByName; }
    public void setApprovedByName(String approvedByName) { this.approvedByName = approvedByName; }

    public BigDecimal getTotalGoldValue() { return totalGoldValue; }
    public void setTotalGoldValue(BigDecimal totalGoldValue) { this.totalGoldValue = totalGoldValue; }

    public BigDecimal getLtvPercentage() { return ltvPercentage; }
    public void setLtvPercentage(BigDecimal ltvPercentage) { this.ltvPercentage = ltvPercentage; }

    public BigDecimal getEligibleAmount() { return eligibleAmount; }
    public void setEligibleAmount(BigDecimal eligibleAmount) { this.eligibleAmount = eligibleAmount; }

    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }

    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }

    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }

    public BigDecimal getInterestAmount() { return interestAmount; }
    public void setInterestAmount(BigDecimal interestAmount) { this.interestAmount = interestAmount; }

    public BigDecimal getTotalPayable() { return totalPayable; }
    public void setTotalPayable(BigDecimal totalPayable) { this.totalPayable = totalPayable; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public BigDecimal getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(BigDecimal outstandingBalance) { this.outstandingBalance = outstandingBalance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getApplicationDate() { return applicationDate; }
    public void setApplicationDate(Date applicationDate) { this.applicationDate = applicationDate; }

    public Date getApprovalDate() { return approvalDate; }
    public void setApprovalDate(Date approvalDate) { this.approvalDate = approvalDate; }

    public Date getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(Date disbursementDate) { this.disbursementDate = disbursementDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getClosedDate() { return closedDate; }
    public void setClosedDate(Date closedDate) { this.closedDate = closedDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public List<GoldDetail> getGoldItems() { return goldItems; }
    public void setGoldItems(List<GoldDetail> goldItems) { this.goldItems = goldItems; }
}
