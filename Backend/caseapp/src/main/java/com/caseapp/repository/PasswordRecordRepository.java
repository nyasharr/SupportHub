package com.caseapp.repository;

import com.caseapp.entity.PasswordRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PasswordRecordRepository extends JpaRepository<PasswordRecord, Long> {
}

