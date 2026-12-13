package com.agile.backlog.service;

import com.agile.backlog.model.User;

import java.util.List;

public interface UserService {

    User create(User user);

    User findById(Long id);

    User findByEmail(String email);

    List<User> findAll();

    User update(Long id, User data);

    void delete(Long id);
}
