package com.agile.backlog.service;

import com.agile.backlog.model.Role;
import com.agile.backlog.model.RoleType;

import java.util.List;

/** Gestion des membres d'un projet (un Role relie un User à un Project). */
public interface RoleService {

    Role assign(Long userId, Long projectId, RoleType type);

    List<Role> findByProject(Long projectId);

    List<Role> findByUser(Long userId);

    void remove(Long roleId);
}
