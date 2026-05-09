package com.mindbridge.mindbridge.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
import java.time.LocalDateTime;

@Entity
@Table(name = "exercises")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposed_by")
    private User proposedBy;

    @Column(nullable = false)
    private String titre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExerciseTypeEnum type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DifficulteEnum difficulte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfilEnum profilCible;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(nullable = false)
    private String reponse;

    private String imagePath;

    private String audioPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusEnum status = StatusEnum.EN_ATTENTE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt; 

    @PrePersist
    public void prePersist() {
       this.createdAt = LocalDateTime.now();
    }
}
