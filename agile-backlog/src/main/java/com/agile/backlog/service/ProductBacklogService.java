package com.agile.backlog.service;

import com.agile.backlog.model.ProductBacklog;

public interface ProductBacklogService {

    ProductBacklog findById(Long id);

    ProductBacklog findByProject(Long projectId);

    ProductBacklog update(Long id, ProductBacklog data);
}
