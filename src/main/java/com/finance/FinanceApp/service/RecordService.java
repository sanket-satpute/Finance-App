package com.finance.FinanceApp.service;

import com.finance.FinanceApp.enums.Category;
import com.finance.FinanceApp.enums.Type;
import com.finance.FinanceApp.exception.RecordNotFoundException;
import com.finance.FinanceApp.model.FinancialRecord;
import com.finance.FinanceApp.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecordService {

    @Autowired
    private FinancialRecordRepository repository;

    public FinancialRecord createRecord(FinancialRecord record) {
        return repository.save(record);
    }

    public Page<FinancialRecord> getAllRecords(Pageable pageable) {
        return repository.findAllByDeletedFalse(pageable);
    }

    public List<FinancialRecord> searchRecords(String keyword) {
        return repository.searchByKeyword(keyword);
    }

    public FinancialRecord updateRecord(Long id, FinancialRecord updatedRecord) {
        return repository.findById(id).map(record -> {
            record.setType(updatedRecord.getType());
            record.setAmount(updatedRecord.getAmount());
            record.setCategory(updatedRecord.getCategory());
            record.setDate(updatedRecord.getDate());
            record.setNote(updatedRecord.getNote());
            return repository.save(record);
        }).orElseThrow(() -> new RecordNotFoundException("Financial record not found with id : " + id)); // Record not found
    }

    public boolean deleteRecord(Long id) {
        return repository.findById(id).map(record -> {
            record.setDeleted(true);
            repository.save(record);
            return true; // Record soft-deleted successfully
        }).orElse(false); // Record not found
    }

    public List<FinancialRecord> filterRecordsByDateRange(String startDate, String endDate) {
        return repository.findByDateBetween(java.sql.Date.valueOf(startDate), java.sql.Date.valueOf(endDate));
    }

    public List<FinancialRecord> filteredRecordsByCategoryAndTypeAndDateRange(Category category, Type type, String startDate, String endDate) {
        return repository.findByCategoryAndTypeAndDateBetween(category, type, java.sql.Date.valueOf(startDate), java.sql.Date.valueOf(endDate));
    }



}
