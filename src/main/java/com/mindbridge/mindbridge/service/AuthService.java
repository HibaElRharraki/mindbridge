package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.AffectationRepository;
import com.mindbridge.mindbridge.repository.ChildRepository;
import com.mindbridge.mindbridge.repository.CommentaireRepository;
import com.mindbridge.mindbridge.repository.NotificationRepository;
import com.mindbridge.mindbridge.repository.UserRepository;
import com.mindbridge.mindbridge.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final ChildRepository childRepository;
    private final CommentaireRepository commentaireRepository;
    private final AffectationRepository affectationRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public String login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email incorrect"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Mot de passe incorrect");
        }

        return jwtUtils.generateJwtToken(email, user.getRole().name());
    }

    public User register(String email, String password, RoleEnum role) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email déjà utilisé");
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .build();

        return userRepository.save(user);
    }

    // Créer compte enseignant — Admin seulement
    public User createEnseignant(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email déjà utilisé");
        }

        User enseignant = User.builder()
            .email(email)
            .passwordHash(passwordEncoder.encode(password))
            .role(RoleEnum.ENSEIGNANT)
            .build();

         return userRepository.save(enseignant);
    }

    @Transactional
   public void deleteUser(UUID userId) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    
    if (user.getRole() == RoleEnum.ADMIN) {
        throw new RuntimeException("Impossible de supprimer un compte Admin");
    }

    if (user.getRole() == RoleEnum.PARENT) {
        childRepository.deleteAll(childRepository.findByParent(user));
    }

    if (user.getRole() == RoleEnum.ENSEIGNANT) {
        commentaireRepository.deleteAll(
            commentaireRepository.findByEnseignant(user));
        affectationRepository.deleteAll(
            affectationRepository.findByEnseignant(user));
    }

    notificationRepository.deleteAll(
        notificationRepository.findByUserOrderByCreatedAtDesc(user));

    userRepository.deleteById(userId);
    }

    // Voir user connecté
    public User getMe(String email) {
         return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Voir tous les users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Voir users par role
    public List<User> getUsersByRole(RoleEnum role) {
        return userRepository.findByRole(role);
    }

    public void changePassword(String email, String oldPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("Ancien mot de passe incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public User updateMe(String currentEmail, String newEmail) {
    if (newEmail != null && !newEmail.equals(currentEmail)) {
        if (userRepository.existsByEmail(newEmail)) {
            throw new RuntimeException("Email deja utilise");
        }
    }
    User user = userRepository.findByEmail(currentEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
    if (newEmail != null && !newEmail.isBlank()) {
        user.setEmail(newEmail);
    }
    return userRepository.save(user);
}
}
