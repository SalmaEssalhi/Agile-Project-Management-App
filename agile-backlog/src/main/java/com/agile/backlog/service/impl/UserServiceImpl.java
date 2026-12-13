package com.agile.backlog.service.impl;

import com.agile.backlog.exception.DuplicateResourceException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.Task;
import com.agile.backlog.model.User;
import com.agile.backlog.repository.UserRepository;
import com.agile.backlog.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User create(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Un utilisateur avec l'email '" + user.getEmail() + "' existe déjà");
        }
        user.setId(null);
        // TODO étape Sécurité : encoder user.getMotDePasse() avec un PasswordEncoder (BCrypt) avant de sauvegarder.
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun utilisateur avec l'email '" + email + "'"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User update(Long id, User data) {
        User user = findById(id);

        if (data.getEmail() != null && !data.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(data.getEmail())) {
                throw new DuplicateResourceException("Un utilisateur avec l'email '" + data.getEmail() + "' existe déjà");
            }
            user.setEmail(data.getEmail());
        }
        if (data.getNom() != null) {
            user.setNom(data.getNom());
        }
        if (data.getMotDePasse() != null && !data.getMotDePasse().isBlank()) {
            // TODO étape Sécurité : encoder le mot de passe.
            user.setMotDePasse(data.getMotDePasse());
        }
        return userRepository.save(user);
    }

    @Override
    public void delete(Long id) {
        User user = findById(id);
        // Les tasks assignées ne sont pas supprimées : elles redeviennent "non assignées".
        for (Task task : user.getTasks()) {
            task.setAssignee(null);
        }
        userRepository.delete(user);
    }
}
