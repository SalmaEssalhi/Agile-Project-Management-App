package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.Epic;
import com.agile.backlog.model.Priority;
import com.agile.backlog.model.ProductBacklog;
import com.agile.backlog.model.Status;
import com.agile.backlog.model.Task;
import com.agile.backlog.model.UserStory;
import com.agile.backlog.repository.EpicRepository;
import com.agile.backlog.repository.ProductBacklogRepository;
import com.agile.backlog.repository.SprintBacklogRepository;
import com.agile.backlog.repository.UserStoryRepository;
import com.agile.backlog.service.UserStoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class UserStoryServiceImpl implements UserStoryService {

    private final UserStoryRepository userStoryRepository;
    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final SprintBacklogRepository sprintBacklogRepository;

    public UserStoryServiceImpl(UserStoryRepository userStoryRepository,
                                EpicRepository epicRepository,
                                ProductBacklogRepository productBacklogRepository,
                                SprintBacklogRepository sprintBacklogRepository) {
        this.userStoryRepository = userStoryRepository;
        this.epicRepository = epicRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
    }

    @Override
    public UserStory create(Long projectId, Long epicId, UserStory userStory) {
        ProductBacklog backlog = findBacklogOfProject(projectId);
        validate(userStory);

        Epic epic = (epicId == null)
                ? findOrCreateDefaultEpic(backlog)
                : findEpicOfBacklog(epicId, backlog);

        userStory.setId(null);
        userStory.setEpic(epic);
        userStory.setSprintBacklog(null);
        userStory.setStatut(Status.TO_DO);
        if (userStory.getPriorite() == null) {
            userStory.setPriorite(Priority.SHOULD_HAVE);
        }
        return userStoryRepository.save(userStory);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStory findById(Long id) {
        return userStoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findByEpic(Long epicId) {
        if (!epicRepository.existsById(epicId)) {
            throw new ResourceNotFoundException("Epic", epicId);
        }
        return userStoryRepository.findByEpicId(epicId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findByProject(Long projectId) {
        ProductBacklog backlog = findBacklogOfProject(projectId);

        // Le tri est fait ici et non en base : priorite est stockée en STRING, donc un ORDER BY SQL
        // trierait par ordre alphabétique (COULD_HAVE avant MUST_HAVE) au lieu de l'ordre MoSCoW de l'enum.
        Comparator<UserStory> parPriorite = Comparator.comparing(UserStory::getPriorite,
                Comparator.nullsLast(Comparator.<Priority>naturalOrder()));
        Comparator<UserStory> parValeurDecroissante = Comparator.comparing(UserStory::getValeurMetier,
                Comparator.nullsLast(Comparator.<Integer>reverseOrder()));

        return userStoryRepository.findByEpicProductBacklogId(backlog.getId()).stream()
                .sorted(parPriorite.thenComparing(parValeurDecroissante))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findBySprint(Long sprintBacklogId) {
        if (!sprintBacklogRepository.existsById(sprintBacklogId)) {
            throw new ResourceNotFoundException("SprintBacklog", sprintBacklogId);
        }
        return userStoryRepository.findBySprintBacklogId(sprintBacklogId);
    }

    @Override
    public UserStory update(Long id, UserStory data) {
        UserStory userStory = findById(id);
        validate(data);

        userStory.setTitre(data.getTitre());
        userStory.setDescription(data.getDescription());
        userStory.setCriteresAcceptation(data.getCriteresAcceptation());
        userStory.setStoryPoints(data.getStoryPoints());
        userStory.setValeurMetier(data.getValeurMetier());
        if (data.getPriorite() != null) {
            userStory.setPriorite(data.getPriorite());
        }
        return userStoryRepository.save(userStory);
    }

    @Override
    public UserStory changeStatus(Long id, Status statut) {
        if (statut == null) {
            throw new BusinessRuleException("Le statut est obligatoire");
        }
        UserStory userStory = findById(id);

        if (statut == Status.DONE) {
            for (Task task : userStory.getTasks()) {
                if (task.getStatut() != Status.DONE) {
                    throw new BusinessRuleException("La User Story ne peut pas être DONE : la task '"
                            + task.getTitre() + "' n'est pas terminée");
                }
            }
        }
        userStory.setStatut(statut);
        return userStoryRepository.save(userStory);
    }

    @Override
    public UserStory moveToEpic(Long id, Long epicId) {
        UserStory userStory = findById(id);
        ProductBacklog backlog = userStory.getEpic().getProductBacklog();
        userStory.setEpic(findEpicOfBacklog(epicId, backlog));
        return userStoryRepository.save(userStory);
    }

    @Override
    public void delete(Long id) {
        userStoryRepository.delete(findById(id));
    }

    // ------------------------------------------------------------------ helpers

    private ProductBacklog findBacklogOfProject(Long projectId) {
        return productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun ProductBacklog pour le projet " + projectId));
    }

    private Epic findEpicOfBacklog(Long epicId, ProductBacklog backlog) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic", epicId));
        if (!epic.getProductBacklog().getId().equals(backlog.getId())) {
            throw new BusinessRuleException("L'Epic " + epicId + " n'appartient pas au Product Backlog de ce projet");
        }
        return epic;
    }

    /** Règle métier (note de l'UML) : une User Story sans Epic choisi est rattachée à l'Epic par défaut. */
    private Epic findOrCreateDefaultEpic(ProductBacklog backlog) {
        return epicRepository.findByProductBacklogIdAndParDefautTrue(backlog.getId())
                .orElseGet(() -> {
                    Epic epic = new Epic();
                    epic.setTitre(Epic.TITRE_PAR_DEFAUT);
                    epic.setDescription("Epic cree automatiquement pour les User Stories sans Epic.");
                    epic.setParDefaut(true);
                    epic.setProductBacklog(backlog);
                    return epicRepository.save(epic);
                });
    }

    private void validate(UserStory userStory) {
        if (userStory.getTitre() == null || userStory.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre de la User Story est obligatoire");
        }
        if (userStory.getStoryPoints() != null && userStory.getStoryPoints() < 0) {
            throw new BusinessRuleException("Les story points ne peuvent pas être négatifs");
        }
        if (userStory.getValeurMetier() != null && userStory.getValeurMetier() < 0) {
            throw new BusinessRuleException("La valeur métier ne peut pas être négative");
        }
    }
}
