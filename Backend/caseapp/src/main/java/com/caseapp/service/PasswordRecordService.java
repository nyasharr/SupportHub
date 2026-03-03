package com.caseapp.service;

import com.caseapp.entity.PasswordRecord;
import com.caseapp.repository.PasswordRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PasswordRecordService {

    private final PasswordRecordRepository passwordRecordRepository;

    public PasswordRecord create(PasswordRecord record) {
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        return passwordRecordRepository.save(record);
    }

    public List<PasswordRecord> getAll() {
        return passwordRecordRepository.findAll();
    }

    public PasswordRecord getById(Long id) {
        return passwordRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Password record not found"));
    }

    public PasswordRecord update(PasswordRecord record) {
        record.setUpdatedAt(LocalDateTime.now());
        return passwordRecordRepository.save(record);
    }

    public void delete(Long id) {
        passwordRecordRepository.deleteById(id);
    }
}

