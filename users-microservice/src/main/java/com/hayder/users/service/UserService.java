package com.hayder.users.service;

import java.util.List;

import com.hayder.users.entities.Role;
import com.hayder.users.entities.User;

public interface UserService {

    User saveUser(User user);

    User findUserByUsername(String username);

    List<User> getAllUsers();

    Role addRole(Role role);

    Role findRoleByRole(String role);

    User addRoleToUser(String username, String rolename);
}
