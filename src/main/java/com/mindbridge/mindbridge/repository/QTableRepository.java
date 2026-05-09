package com.mindbridge.mindbridge.repository;

import com.mindbridge.mindbridge.model.QTable;
import com.mindbridge.mindbridge.model.ProfilEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QTableRepository extends JpaRepository<QTable, UUID> {
    Optional<QTable> findByProfilAndStateAndAction(
        ProfilEnum profil, Integer state, Integer action);
}
