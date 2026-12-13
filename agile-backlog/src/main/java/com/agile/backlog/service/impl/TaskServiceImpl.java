package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.RoleType;
import com.agile.backlog.model.Status;
import com.agile.backlog.model.Task;
import com.agile.backlog.model.User;
import com.agile.backlog.model.UserStory;
import com.agile.backlog.repository.RoleRepository;
import com.agile.backlog.repository.TaskRepository;
import com.agile.backlog.repository.UserRepository;
import com.agile.backlog.repository.UserStoryRepository;
import com.agile.backlog.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public TaskServiceImpl(TaskRepository taskRepository,
                           UserStoryRepository userStoryRepository,
                           UserRepository userRepository,
                           RoleRepository roleRepository) {
        this.taskRepository = taskRepository;
        this.userStoryRepository = userStoryRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public Task create(Long userStoryId, Task task) {
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", userStoryId));
        if (task.getTitre() == null || task.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre de la task est obligatoire");
        }

        task.setId(null);
        task.setUserStory(userStory);
        task.setAssignee(null);
        task.setStatut(Status.TO_DO);
        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Task findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findByUserStory(Long userStoryId) {
        if (!userStoryRepository.existsById(userStoryId)) {
            throw new ResourceNotFoundException("UserStory", userStoryId);
        }
        return taskRepository.findByUserStoryId(userStoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findByAssignee(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Utilisateur", userId);
        }
        return taskRepository.findByAssigneeId(userId);
    }

    @Override
    public Task update(Long id, Task data) {
        Task task = findById(id);
        if (data.getTitre() == null || data.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre de la task est obligatoire");
        }
        task.setTitre(data.getTitre());
        task.setDescription(data.getDescription());
        return taskRepository.save(task);
    }

    @Override
    public Task changeStatus(Long id, Status statut) {
        if (statut == null) {
            throw new BusinessRuleException("Le statut est obligatoire");
        }
        Task task = findById(id);
        task.setStatut(statut);
        return taskRepository.save(task);
    }

    @Override
    public Task assign(Long taskId, Long userId) {
        Task task = findById(taskId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        // Seul un développeur du projet peut se voir affecter une task.
        Long projectId = task.getUserStory().getEpic().getProductBacklog().getProject().getId();
        if (!roleRepository.existsByUserIdAndProjectIdAndType(userId, projectId, RoleType.DEVELOPPEUR)) {
            throw new BusinessRuleException("L'utilisateur " + userId + " n'est pas développeur sur le projet " + projectId);
        }

        task.setAssignee(user);
        return taskRepository.save(task);
    }

    @Override
    public Task unassign(Long taskId) {
        Task task = findById(taskId);
        task.setAssignee(null);
        return taskRepository.save(task);
    }

    @Override
    public void delete(Long id) {
        taskRepository.delete(findById(id));
    }
}
