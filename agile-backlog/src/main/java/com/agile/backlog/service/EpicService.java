package com.agile.backlog.service;

import com.agile.backlog.model.Epic;

import java.util.List;

public interface EpicService {

    Epic create(Long productBacklogId, Epic epic);

    Epic findById(Long id);

    List<Epic> findByProductBacklog(Long productBacklogId);

    Epic update(Long id, Epic data);

    void delete(Long id);
}
