package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.ProductBacklog;
import com.agile.backlog.repository.ProductBacklogRepository;
import com.agile.backlog.service.ProductBacklogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductBacklogServiceImpl implements ProductBacklogService {

    private final ProductBacklogRepository productBacklogRepository;

    public ProductBacklogServiceImpl(ProductBacklogRepository productBacklogRepository) {
        this.productBacklogRepository = productBacklogRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductBacklog findById(Long id) {
        return productBacklogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductBacklog", id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductBacklog findByProject(Long projectId) {
        return productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun ProductBacklog pour le projet " + projectId));
    }

    @Override
    public ProductBacklog update(Long id, ProductBacklog data) {
        ProductBacklog backlog = findById(id);
        if (data.getNom() == null || data.getNom().isBlank()) {
            throw new BusinessRuleException("Le nom du Product Backlog est obligatoire");
        }
        backlog.setNom(data.getNom());
        backlog.setDescription(data.getDescription());
        return productBacklogRepository.save(backlog);
    }
}
