package com.emsi.Ai_resumer.repository;

import com.emsi.Ai_resumer.entity.DocumentSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentSummaryRepository extends JpaRepository<DocumentSummary, Long> {
}
