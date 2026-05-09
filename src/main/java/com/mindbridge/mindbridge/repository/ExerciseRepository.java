package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {
    List<Exercise> findByStatus(StatusEnum status);
    List<Exercise> findByProfilCibleAndDifficulteAndStatus(
        ProfilEnum profil, DifficulteEnum difficulte, StatusEnum status);
    List<Exercise> findByProposedBy(User user);
    long countByStatus(StatusEnum status);
    
    @Query("SELECT e FROM Exercise e WHERE e.profilCible = :profil " +
       "AND e.difficulte = :difficulte AND e.status = :status " +
       "AND e.id NOT IN (SELECT s.exercise.id FROM Session s WHERE s.child.id = :childId)")
    List<Exercise> findNotDoneByChild(@Param("childId") UUID childId,
                                   @Param("profil") ProfilEnum profil,
                                   @Param("difficulte") DifficulteEnum difficulte,
                                   @Param("status") StatusEnum status);
}
