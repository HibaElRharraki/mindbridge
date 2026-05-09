package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.Badge;
import com.mindbridge.mindbridge.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, UUID> {
    List<Badge> findByChild(Child child);
}
