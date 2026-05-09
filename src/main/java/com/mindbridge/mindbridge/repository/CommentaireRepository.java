package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.Commentaire;
import com.mindbridge.mindbridge.model.User;
import com.mindbridge.mindbridge.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface CommentaireRepository extends JpaRepository<Commentaire, UUID> {
    List<Commentaire> findByChildOrderByCreatedAtDesc(Child child);
    List<Commentaire> findByEnseignant(User enseignant);
}
