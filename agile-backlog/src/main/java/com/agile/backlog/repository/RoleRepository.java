package com.agile.backlog.repository;

import com.agile.backlog.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Long> {

    List<Role> findByProjectId(Long projectId);

    List<Role> findByUserId(Long userId);

    boolean existsByUserIdAndProjectIdAndType(Long userId, Long projectId, RoleType type);
}
