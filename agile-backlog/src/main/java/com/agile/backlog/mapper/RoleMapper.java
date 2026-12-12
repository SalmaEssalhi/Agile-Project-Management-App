package com.agile.backlog.mapper;

import com.agile.backlog.dto.RoleRequest;
import com.agile.backlog.dto.RoleResponse;
import com.agile.backlog.model.Project;
import com.agile.backlog.model.Role;
import com.agile.backlog.model.User;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    /** L'utilisateur et le projet sont charges par le service (ids du chemin et de la requete). */
    public Role toEntity(RoleRequest request, User user, Project project) {
        Role role = new Role();
        role.setType(request.type());
        role.setUser(user);
        role.setProject(project);
        return role;
    }

    public RoleResponse toResponse(Role role) {
        Long userId = role.getUser() != null ? role.getUser().getId() : null;
        String userNom = role.getUser() != null ? role.getUser().getNom() : null;
        Long projectId = role.getProject() != null ? role.getProject().getId() : null;
        return new RoleResponse(role.getId(), userId, userNom, projectId, role.getType());
    }

    public List<RoleResponse> toResponseList(List<Role> roles) {
        return roles.stream().map(this::toResponse).toList();
    }
}
