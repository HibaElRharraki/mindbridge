package com.mindbridge.mindbridge.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
import java.time.LocalDateTime;

@Entity
@Table(name = "q_table")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QTable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfilEnum profil;

    @Column(nullable = false)
    private Integer state;

    @Column(nullable = false)
    private Integer action;

    @Column(nullable = false)
    private Float qValue;

    
    @Column(nullable = false)
    private LocalDateTime updatedAt ;

    @PrePersist
    public void prePersist() {
      this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
