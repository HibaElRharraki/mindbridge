package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BadgeService {

    private final BadgeRepository badgeRepository;
    private final ChildRepository childRepository;

    // Voir tous les badges d'un enfant
    public List<Badge> getBadgesByChild(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return badgeRepository.findByChild(child);
    }

    // Total points d'un enfant
    public Integer getTotalPoints(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return badgeRepository.findByChild(child)
                .stream()
                .mapToInt(Badge::getPoints)
                .sum();
    }
}
