package com.finance.FinanceApp.dto;

import com.finance.FinanceApp.enums.Category;

import java.util.Map;

public class DashboardResponseDTO {
    private Double totalIncome;
    private Double totalExpense;
    private Double netBalance;
    private Map<Category, Double> categoryBreakdown;

    // Constructors, Getters, and Setters
    public DashboardResponseDTO(Double income, Double expense, Map<Category, Double> breakdown) {
        this.totalIncome = (income != null) ? income : 0.0;
        this.totalExpense = (expense != null) ? expense : 0.0;
        this.netBalance = this.totalIncome - this.totalExpense;
        this.categoryBreakdown = breakdown;
    }
}