package com.finance.FinanceApp.model;

import com.finance.FinanceApp.enums.Category;
import com.finance.FinanceApp.enums.Type;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class FinancialRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Type is required")
    @Enumerated(EnumType.STRING)
    private Type type; // (ENUM: INCOME, EXPENSE)

    @Positive(message = "Amount must be greater than zero")
    private double amount;

    @NotNull(message = "Category cannot be blank")
    @Enumerated(EnumType.STRING)
    private Category category; // (ENUM: SALARY, GROCERIES, ENTERTAINMENT, etc.)

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Date cannot be in the future")
    private Date date; // ISO 8601 format

    @Size(max = 255, message = "Note is too long")
    private String note;

    @NotNull(message = "creator cannot be empty")
    private String createdBy; // User ID
    private String createdAt; // ISO 8601 format

    private boolean deleted = false;
}
