package com.finance.service;

import com.finance.dto.RecordRequest;
import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import com.finance.enums.RecordType;
import com.finance.repository.FinancialRecordRepository;
import com.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public List<FinancialRecord> getAll(RecordType type, String category, LocalDate from, LocalDate to) {
        return recordRepository.findWithFilters(type, category, from, to);
    }

    public FinancialRecord getById(Long id) {
        return recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Record not found with id: " + id));
    }

    public FinancialRecord create(RecordRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FinancialRecord record = new FinancialRecord();
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setNotes(request.getNotes());
        record.setCreatedBy(user);
        record.setCreatedByName(user.getName());
        record.setDeleted(false);

        return recordRepository.save(record);
    }

    public FinancialRecord update(Long id, RecordRequest request, String userEmail) {
        FinancialRecord record = getById(id);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getAmount()   != null) record.setAmount(request.getAmount());
        if (request.getType()     != null) record.setType(request.getType());
        if (request.getCategory() != null) record.setCategory(request.getCategory());
        if (request.getDate()     != null) record.setDate(request.getDate());
        if (request.getNotes()    != null) record.setNotes(request.getNotes());
        record.setUpdatedBy(user);
        record.setUpdatedByName(user.getName());

        return recordRepository.save(record);
    }

    public void delete(Long id) {
        FinancialRecord record = getById(id);
        record.setDeleted(true);
        recordRepository.save(record);
    }
}
