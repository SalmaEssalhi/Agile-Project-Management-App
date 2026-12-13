package com.agile.backlog.mapper;

import com.agile.backlog.dto.ProductBacklogRequest;
import com.agile.backlog.dto.ProductBacklogResponse;
import com.agile.backlog.model.ProductBacklog;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProductBacklogMapper {

    public ProductBacklog toEntity(ProductBacklogRequest request) {
        ProductBacklog backlog = new ProductBacklog();
        updateEntity(backlog, request);
        return backlog;
    }

    public void updateEntity(ProductBacklog backlog, ProductBacklogRequest request) {
        backlog.setNom(request.nom());
        backlog.setDescription(request.description());
    }

    public ProductBacklogResponse toResponse(ProductBacklog backlog) {
        Long projectId = backlog.getProject() != null ? backlog.getProject().getId() : null;
        return new ProductBacklogResponse(
                backlog.getId(), backlog.getNom(), backlog.getDescription(), projectId);
    }

    public List<ProductBacklogResponse> toResponseList(List<ProductBacklog> backlogs) {
        return backlogs.stream().map(this::toResponse).toList();
    }
}
