package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.Session;
import com.mindbridge.mindbridge.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {
    List<Session> findTop3ByChildOrderByCreatedAtDesc(Child child);
    List<Session> findByChildOrderByCreatedAtDesc(Child child);
    @Query("SELECT s FROM Session s WHERE s.child IN :children")
     List<Session> findByChildrenIn(@Param("children") List<Child> children);
}
