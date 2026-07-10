package com.example.assignment2.repository;

import com.example.assignment2.model.BatchJobAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatchRepository extends JpaRepository<BatchJobAudit, Long> {
}
