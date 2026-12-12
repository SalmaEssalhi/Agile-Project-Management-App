package com.agile.backlog.repository;

import com.agile.backlog.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EpicRepository extends JpaRepository<Epic, Long> {

    List<Epic> findByProductBacklogId(Long productBacklogId);

    Optional<Epic> findByProductBacklogIdAndParDefautTrue(Long productBacklogId);
}
