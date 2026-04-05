package com.finance.FinanceApp.service;

import com.finance.FinanceApp.dto.DashboardResponseDTO;
import com.finance.FinanceApp.dto.MonthlyTrendDTO;
import com.finance.FinanceApp.enums.Category;
import com.finance.FinanceApp.enums.Type;
import com.finance.FinanceApp.model.FinancialRecord;
import com.finance.FinanceApp.repository.FinancialRecordRepository;
import com.finance.FinanceApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    FinancialRecordRepository recordRepository;
    @Autowired
    private UserRepository userRepository;

    public DashboardResponseDTO getDashboardSummary() {
        // 1. Fetch Total Income
        Double totalIncome = recordRepository.sumAmountByType(Type.INCOME);

        // 2. Fetch Total Expense
        Double totalExpense = recordRepository.sumAmountByType(Type.EXPENSE);

        // 3. Fetch Category Breakdown
        List<Object[]> rawCategories = recordRepository.getCategorySummaries();
        Map<Category, Double> categoryMap = new HashMap<>();

        for (Object[] result : rawCategories) {
            Category cat = (Category) result[0];
            Double sum = (Double) result[1];
            categoryMap.put(cat, sum);
        }

        // 4. Return the packaged DTO
        return new DashboardResponseDTO(totalIncome, totalExpense, categoryMap);
    }

    public List<MonthlyTrendDTO> getMonthlyTrends() {
        List<Object[]> rawTrends = recordRepository.getMonthlyTrendsRaw();
        List<MonthlyTrendDTO> trends = new ArrayList<>();

        for (Object[] row : rawTrends) {
            trends.add(new MonthlyTrendDTO(
                    (String) row[0],           // Month Name
                    ((Number) row[1]).doubleValue(), // Income
                    ((Number) row[2]).doubleValue()  // Expense
            ));
        }
        return trends;
    }

    public List<FinancialRecord> getRecentActivity(int count) {
        return recordRepository.findAllByDeletedFalseOrderByDateDesc(PageRequest.of(0, count));
    }
}
