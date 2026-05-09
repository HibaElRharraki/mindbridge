package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.Report;
import com.mindbridge.mindbridge.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {
    List<Report> findByChildOrderByCreatedAtDesc(Child child);
}
