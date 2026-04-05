package com.finance.FinanceApp.service;

import com.finance.FinanceApp.enums.Category;
import com.finance.FinanceApp.model.FinancialRecord;
import com.finance.FinanceApp.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class FinanceService {

    @Autowired
    private FinancialRecordRepository repository;

    public List<FinancialRecord> getMonthlyRecord(Date start, Date end) {
        return repository.findByDateBetween(start, end);
    }

    public List<FinancialRecord> getExpensesByCategory(Category category) {
        return repository.findByCategory(category);
    }

}
