package com.hayder.users.web;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.hayder.users.entities.User;
import com.hayder.users.service.UserService;

@RestController
@CrossOrigin(origins = "*")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Atelier 19 : inscription des utilisateurs (User Registration).
     * Le role USER est attribue automatiquement.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Nom d'utilisateur et mot de passe sont obligatoires."));
        }

        if (userService.findUserByUsername(user.getUsername()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Nom d'utilisateur deja utilise."));
        }

        user.setEnabled(true);
        User saved = userService.saveUser(user);
        userService.addRoleToUser(saved.getUsername(), "USER");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Compte cree avec succes.",
                        "username", saved.getUsername()));
    }

    /** Profil de l'utilisateur connecte (token JWT requis). */
    @GetMapping("/profile")
    public ResponseEntity<?> profile(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentification requise."));
        }
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .toList()));
    }

    /** Atelier 14 : seules les interfaces autorisees sont accessibles a l'ADMIN. */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
}
