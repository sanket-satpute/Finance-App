package com.finance.FinanceApp.repository;

import com.finance.FinanceApp.enums.Category;
import com.finance.FinanceApp.enums.Type;
import com.finance.FinanceApp.model.FinancialRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    List<FinancialRecord> findAllByDeletedFalseOrderByDateDesc(Pageable pageable);

    Page<FinancialRecord> findAllByDeletedFalse(Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.deleted = false AND LOWER(f.note) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<FinancialRecord> searchByKeyword(@Param("keyword") String keyword);

    List<FinancialRecord> findByDateBetween(Date startDate, Date endDate);

    List<FinancialRecord> findByCategory(Category category);

    List<FinancialRecord> findByType(Type type);

    List<FinancialRecord> findByCategoryAndDateBetween(Category category, String startDate, String endDate);

    List<FinancialRecord> findByTypeAndCategory(Type type, Category category);

    // Sum amount by type (INCOME or EXPENSE)
    @Query("SELECT SUM(f.amount) FROM FinancialRecord f WHERE f.type = :type AND f.deleted = false")
    Double sumAmountByType(@Param("type") Type type);

    // Get total amount per category
    // Returns a List of Object arrays: [CategoryName, SumAmount]
    @Query("SELECT f.category, SUM(f.amount) FROM FinancialRecord f WHERE f.deleted = false GROUP BY f.category")
    List<Object[]> getCategorySummaries();

    List<FinancialRecord> findByCategoryAndTypeAndDateBetween(Category category, Type type, Date startDate, Date endDate);

    @Query(value = "SELECT " +
            "UPPER(MONTHNAME(date)) as month, " +
            "SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as income, " +
            "SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as expense " +
            "FROM financial_record " +
            "WHERE deleted = false AND date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
            "GROUP BY YEAR(date), MONTH(date), month " +
            "ORDER BY YEAR(date) DESC, MONTH(date) DESC",
            nativeQuery = true)
    List<Object[]> getMonthlyTrendsRaw();
}
