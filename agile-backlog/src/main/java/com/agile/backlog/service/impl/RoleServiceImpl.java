package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.DuplicateResourceException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.Project;
import com.agile.backlog.model.Role;
import com.agile.backlog.model.RoleType;
import com.agile.backlog.model.User;
import com.agile.backlog.repository.ProjectRepository;
import com.agile.backlog.repository.RoleRepository;
import com.agile.backlog.repository.UserRepository;
import com.agile.backlog.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public RoleServiceImpl(RoleRepository roleRepository,
                           UserRepository userRepository,
                           ProjectRepository projectRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public Role assign(Long userId, Long projectId, RoleType type) {
        if (type == null) {
            throw new BusinessRuleException("Le type de rôle est obligatoire");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projectId));

        if (roleRepository.existsByUserIdAndProjectIdAndType(userId, projectId, type)) {
            throw new DuplicateResourceException("L'utilisateur " + userId + " est déjà " + type
                    + " sur le projet " + projectId);
        }

        Role role = new Role();
        role.setType(type);
        role.setUser(user);
        role.setProject(project);
        return roleRepository.save(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> findByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Projet", projectId);
        }
        return roleRepository.findByProjectId(projectId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> findByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Utilisateur", userId);
        }
        return roleRepository.findByUserId(userId);
    }

    @Override
    public void remove(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle", roleId));
        roleRepository.delete(role);
    }
}
