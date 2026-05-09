package com.mindbridge.mindbridge.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", nullable = false)
    private Child child;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercice_id", nullable = false)
    private Exercise exercise;

    @Column(nullable = false)
    private Float score;


    @Builder.Default
    @Column(nullable = false)
    private Integer tempsReponse = 0;

    @Column(nullable = false)
    private Integer stateAvant;

    @Column(nullable = false)
    private Integer actionChoisie;

    @Column(nullable = false)
    private Float reward;

    private String feedback;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
      this.createdAt = LocalDateTime.now();
    }
}
