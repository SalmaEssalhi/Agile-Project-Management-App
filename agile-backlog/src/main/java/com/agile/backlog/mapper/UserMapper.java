package com.agile.backlog.mapper;

import com.agile.backlog.dto.UserRequest;
import com.agile.backlog.dto.UserResponse;
import com.agile.backlog.model.User;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequest request) {
        User user = new User();
        updateEntity(user, request);
        return user;
    }

    public void updateEntity(User user, UserRequest request) {
        user.setNom(request.nom());
        user.setEmail(request.email());
        // NB : le mot de passe sera hache dans le service quand Spring Security sera ajoute.
        user.setMotDePasse(request.motDePasse());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getNom(), user.getEmail());
    }

    public List<UserResponse> toResponseList(List<User> users) {
        return users.stream().map(this::toResponse).toList();
    }
}
