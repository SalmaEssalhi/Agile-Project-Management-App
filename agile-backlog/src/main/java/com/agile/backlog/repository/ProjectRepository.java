package com.agile.backlog.repository;

import com.agile.backlog.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
