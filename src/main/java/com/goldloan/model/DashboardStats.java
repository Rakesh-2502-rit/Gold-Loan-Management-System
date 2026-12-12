package com.goldloan.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardStats {
    private int totalCustomers;
    private int totalLoans;
    private int activeLoans;
    private int pendingLoans;
    private int approvedLoans;
    private int rejectedLoans;
    private int closedLoans;
    private BigDecimal totalLoanAmount = BigDecimal.ZERO;
    private BigDecimal totalRepaymentsCollected = BigDecimal.ZERO;
    private BigDecimal totalOutstandingBalance = BigDecimal.ZERO;
    private BigDecimal totalPledgedGoldValue = BigDecimal.ZERO;
    private Map<String, Integer> loanStatusCounts = new LinkedHashMap<>();
    private List<MonthlyCollection> monthlyCollections = new ArrayList<>();
    private List<Customer> recentCustomers = new ArrayList<>();
    private List<Repayment> recentTransactions = new ArrayList<>();

    public static class MonthlyCollection {
        private final String monthLabel;
        private final BigDecimal amount;

        public MonthlyCollection(String monthLabel, BigDecimal amount) {
            this.monthLabel = monthLabel;
            this.amount = amount;
        }

        public String getMonthLabel() { return monthLabel; }
        public BigDecimal getAmount() { return amount; }
    }

    public int getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(int totalCustomers) { this.totalCustomers = totalCustomers; }

    public int getTotalLoans() { return totalLoans; }
    public void setTotalLoans(int totalLoans) { this.totalLoans = totalLoans; }

    public int getActiveLoans() { return activeLoans; }
    public void setActiveLoans(int activeLoans) { this.activeLoans = activeLoans; }

    public int getPendingLoans() { return pendingLoans; }
    public void setPendingLoans(int pendingLoans) { this.pendingLoans = pendingLoans; }

    public int getApprovedLoans() { return approvedLoans; }
    public void setApprovedLoans(int approvedLoans) { this.approvedLoans = approvedLoans; }

    public int getRejectedLoans() { return rejectedLoans; }
    public void setRejectedLoans(int rejectedLoans) { this.rejectedLoans = rejectedLoans; }

    public int getClosedLoans() { return closedLoans; }
    public void setClosedLoans(int closedLoans) { this.closedLoans = closedLoans; }

    public BigDecimal getTotalLoanAmount() { return totalLoanAmount; }
    public void setTotalLoanAmount(BigDecimal totalLoanAmount) { this.totalLoanAmount = totalLoanAmount; }

    public BigDecimal getTotalRepaymentsCollected() { return totalRepaymentsCollected; }
    public void setTotalRepaymentsCollected(BigDecimal totalRepaymentsCollected) { this.totalRepaymentsCollected = totalRepaymentsCollected; }

    public BigDecimal getTotalOutstandingBalance() { return totalOutstandingBalance; }
    public void setTotalOutstandingBalance(BigDecimal totalOutstandingBalance) { this.totalOutstandingBalance = totalOutstandingBalance; }

    public BigDecimal getTotalPledgedGoldValue() { return totalPledgedGoldValue; }
    public void setTotalPledgedGoldValue(BigDecimal totalPledgedGoldValue) { this.totalPledgedGoldValue = totalPledgedGoldValue; }

    public Map<String, Integer> getLoanStatusCounts() { return loanStatusCounts; }
    public void setLoanStatusCounts(Map<String, Integer> loanStatusCounts) { this.loanStatusCounts = loanStatusCounts; }

    public List<MonthlyCollection> getMonthlyCollections() { return monthlyCollections; }
    public void setMonthlyCollections(List<MonthlyCollection> monthlyCollections) { this.monthlyCollections = monthlyCollections; }

    public List<Customer> getRecentCustomers() { return recentCustomers; }
    public void setRecentCustomers(List<Customer> recentCustomers) { this.recentCustomers = recentCustomers; }

    public List<Repayment> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<Repayment> recentTransactions) { this.recentTransactions = recentTransactions; }
}
