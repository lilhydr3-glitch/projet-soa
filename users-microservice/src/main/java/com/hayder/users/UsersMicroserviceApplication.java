package com.hayder.users;

import jakarta.annotation.PostConstruct;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.hayder.users.entities.Role;
import com.hayder.users.entities.User;
import com.hayder.users.service.UserService;

@SpringBootApplication
public class UsersMicroserviceApplication {

    private final UserService userService;

    public UsersMicroserviceApplication(UserService userService) {
        this.userService = userService;
    }

    public static void main(String[] args) {
        SpringApplication.run(UsersMicroserviceApplication.class, args);
    }

    /**
     * Donnees de demonstration : roles et comptes crees au demarrage.
     * Les mots de passe sont chiffres avec BCrypt par UserServiceImpl.
     */
    @PostConstruct
    void initUsers() {
        if (userService.findRoleByRole("ADMIN") == null) {
            userService.addRole(new Role(null, "ADMIN"));
        }
        if (userService.findRoleByRole("USER") == null) {
            userService.addRole(new Role(null, "USER"));
        }

        if (userService.findUserByUsername("admin") == null) {
            userService.saveUser(new User(null, "admin", "123", true, null));
            userService.addRoleToUser("admin", "ADMIN");
            userService.addRoleToUser("admin", "USER");
        }
        if (userService.findUserByUsername("hayder") == null) {
            userService.saveUser(new User(null, "hayder", "123", true, null));
            userService.addRoleToUser("hayder", "USER");
        }
        if (userService.findUserByUsername("yassine") == null) {
            userService.saveUser(new User(null, "yassine", "123", true, null));
            userService.addRoleToUser("yassine", "USER");
        }
    }
}
