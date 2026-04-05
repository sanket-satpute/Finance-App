package com.finance.FinanceApp.service;

import com.finance.FinanceApp.enums.Category;
import com.finance.FinanceApp.enums.Type;
import com.finance.FinanceApp.exception.RecordNotFoundException;
import com.finance.FinanceApp.model.FinancialRecord;
import com.finance.FinanceApp.repository.FinancialRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecordServiceTest {

    @Mock
    private FinancialRecordRepository repository;

    @InjectMocks
    private RecordService recordService;

    private FinancialRecord createSampleRecord() {
        FinancialRecord record = new FinancialRecord();
        record.setId(1L);
        record.setType(Type.INCOME);
        record.setAmount(5000.0);
        record.setCategory(Category.SALARY);
        record.setDate(new Date());
        record.setNote("Monthly salary");
        record.setCreatedBy("admin");
        return record;
    }

    @Test
    void createRecord_shouldSaveAndReturnRecord() {
        FinancialRecord record = createSampleRecord();
        when(repository.save(any(FinancialRecord.class))).thenReturn(record);

        FinancialRecord result = recordService.createRecord(record);

        assertNotNull(result);
        assertEquals(5000.0, result.getAmount());
        assertEquals(Type.INCOME, result.getType());
        verify(repository, times(1)).save(record);
    }

    @Test
    void getAllRecords_shouldReturnPagedResults() {
        FinancialRecord record = createSampleRecord();
        Page<FinancialRecord> page = new PageImpl<>(List.of(record));
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAllByDeletedFalse(pageable)).thenReturn(page);

        Page<FinancialRecord> result = recordService.getAllRecords(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(5000.0, result.getContent().get(0).getAmount());
    }

    @Test
    void updateRecord_shouldUpdateExistingRecord() {
        FinancialRecord existing = createSampleRecord();
        FinancialRecord updated = createSampleRecord();
        updated.setAmount(6000.0);
        updated.setNote("Updated salary");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(FinancialRecord.class))).thenReturn(existing);

        FinancialRecord result = recordService.updateRecord(1L, updated);

        assertNotNull(result);
        assertEquals(6000.0, result.getAmount());
        assertEquals("Updated salary", result.getNote());
        verify(repository, times(1)).save(existing);
    }

    @Test
    void updateRecord_shouldThrowWhenNotFound() {
        FinancialRecord updated = createSampleRecord();
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class, () -> recordService.updateRecord(99L, updated));
    }

    @Test
    void deleteRecord_shouldSoftDelete() {
        FinancialRecord record = createSampleRecord();
        when(repository.findById(1L)).thenReturn(Optional.of(record));
        when(repository.save(any(FinancialRecord.class))).thenReturn(record);

        boolean result = recordService.deleteRecord(1L);

        assertTrue(result);
        assertTrue(record.isDeleted());
        verify(repository, times(1)).save(record);
        verify(repository, never()).delete(any());
    }

    @Test
    void deleteRecord_shouldReturnFalseWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        boolean result = recordService.deleteRecord(99L);

        assertFalse(result);
    }

    @Test
    void searchRecords_shouldReturnMatchingRecords() {
        FinancialRecord record = createSampleRecord();
        when(repository.searchByKeyword("salary")).thenReturn(List.of(record));

        List<FinancialRecord> results = recordService.searchRecords("salary");

        assertEquals(1, results.size());
        assertEquals("Monthly salary", results.get(0).getNote());
    }
}
