package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.Epic;
import com.agile.backlog.model.ProductBacklog;
import com.agile.backlog.repository.EpicRepository;
import com.agile.backlog.repository.ProductBacklogRepository;
import com.agile.backlog.service.EpicService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EpicServiceImpl implements EpicService {

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;

    public EpicServiceImpl(EpicRepository epicRepository, ProductBacklogRepository productBacklogRepository) {
        this.epicRepository = epicRepository;
        this.productBacklogRepository = productBacklogRepository;
    }

    @Override
    public Epic create(Long productBacklogId, Epic epic) {
        ProductBacklog backlog = productBacklogRepository.findById(productBacklogId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductBacklog", productBacklogId));
        if (epic.getTitre() == null || epic.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre de l'Epic est obligatoire");
        }

        epic.setId(null);
        epic.setParDefaut(false); // seul le système crée l'Epic par défaut
        epic.setProductBacklog(backlog);
        return epicRepository.save(epic);
    }

    @Override
    @Transactional(readOnly = true)
    public Epic findById(Long id) {
        return epicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Epic", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Epic> findByProductBacklog(Long productBacklogId) {
        if (!productBacklogRepository.existsById(productBacklogId)) {
            throw new ResourceNotFoundException("ProductBacklog", productBacklogId);
        }
        return epicRepository.findByProductBacklogId(productBacklogId);
    }

    @Override
    public Epic update(Long id, Epic data) {
        Epic epic = findById(id);
        if (data.getTitre() == null || data.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre de l'Epic est obligatoire");
        }
        epic.setTitre(data.getTitre());
        epic.setDescription(data.getDescription());
        return epicRepository.save(epic);
    }

    @Override
    public void delete(Long id) {
        Epic epic = findById(id);
        if (epic.isParDefaut()) {
            throw new BusinessRuleException("L'Epic par défaut ne peut pas être supprimé");
        }
        if (!epic.getUserStories().isEmpty()) {
            throw new BusinessRuleException("Impossible de supprimer un Epic qui contient encore des User Stories : "
                    + "déplacez-les d'abord vers un autre Epic");
        }
        epicRepository.delete(epic);
    }
}
