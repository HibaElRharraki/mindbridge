package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentaireService {

    private final CommentaireRepository commentaireRepository;
    private final ChildRepository childRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // Ajouter commentaire (Enseignant)
    @Transactional
    public Commentaire addCommentaire(UUID enseignantId, UUID childId, String contenu) {
        User enseignant = userRepository.findById(enseignantId)
                .orElseThrow(() -> new RuntimeException("Enseignant not found"));
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));

        Commentaire commentaire = Commentaire.builder()
                .enseignant(enseignant)
                .child(child)
                .contenu(contenu)
                .build();

        Commentaire saved = commentaireRepository.save(commentaire);

        // Notifier le parent 
        notificationService.send(
                child.getParent().getId(),
                enseignant.getEmail() + " a ajouté un commentaire sur " + child.getNom(),
                NotifTypeEnum.NOUVEAU_COMMENTAIRE
        );

        return saved;
    }

    // Voir commentaires d'un enfant (Enseignant + Parent)
    public List<Commentaire> getCommentairesByChild(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return commentaireRepository.findByChildOrderByCreatedAtDesc(child);
    }

    // Modifier commentaire — vérifier que c'est le même enseignant
    public Commentaire updateCommentaire(UUID commentaireId, UUID enseignantId, String contenu) {
        Commentaire commentaire = commentaireRepository.findById(commentaireId)
            .orElseThrow(() -> new RuntimeException("Commentaire not found"));

    // Check wach nfs enseignant
        if (!commentaire.getEnseignant().getId().equals(enseignantId)) {
          throw new RuntimeException("Vous ne pouvez pas modifier ce commentaire");
        }

         commentaire.setContenu(contenu);
        return commentaireRepository.save(commentaire);
    }

// Supprimer commentaire — vérifier que c'est le même enseignant
    public void deleteCommentaire(UUID commentaireId, UUID enseignantId) {
        Commentaire commentaire = commentaireRepository.findById(commentaireId)
            .orElseThrow(() -> new RuntimeException("Commentaire not found"));

    // Check wach nfs enseignant
        if (!commentaire.getEnseignant().getId().equals(enseignantId)) {
        throw new RuntimeException("Vous ne pouvez pas supprimer ce commentaire");
        }

         commentaireRepository.deleteById(commentaireId);
    }
}
