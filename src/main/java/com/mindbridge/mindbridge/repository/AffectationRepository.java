package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.Affectation;
import com.mindbridge.mindbridge.model.Child;
import com.mindbridge.mindbridge.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AffectationRepository extends JpaRepository<Affectation, UUID> {
    List<Affectation> findByEnseignant(User enseignant);
    List<Affectation> findByChild(Child child);
    Optional<Affectation> findByChildAndEnseignant(Child child, User enseignant);
}
