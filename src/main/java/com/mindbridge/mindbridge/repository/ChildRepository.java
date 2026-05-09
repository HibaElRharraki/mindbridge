package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.Child;
import com.mindbridge.mindbridge.model.ProfilEnum;
import com.mindbridge.mindbridge.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ChildRepository extends JpaRepository<Child, UUID> {
    List<Child> findByParent(User parent);
    // Voir enfants par enseignant (via affectation)
    @Query("SELECT c FROM Child c JOIN Affectation a ON a.child = c WHERE a.enseignant = :enseignant")
    List<Child> findByEnseignant(@Param("enseignant") User enseignant);
    List<Child> findByProfil(ProfilEnum profil);
}
