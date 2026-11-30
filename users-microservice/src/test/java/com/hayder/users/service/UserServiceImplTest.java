package com.hayder.users.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.hayder.users.entities.Role;
import com.hayder.users.entities.User;
import com.hayder.users.repos.RoleRepository;
import com.hayder.users.repos.UserRepository;

/**
 * Tests unitaires (sans base de donnees) du service utilisateurs.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRep;

    @Mock
    private RoleRepository roleRep;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl service;

    @Test
    void saveUser_chiffreLeMotDePasse_etInitialiseLesRoles() {
        User user = new User(null, "nouveau", "clair", true, null);
        when(passwordEncoder.encode("clair")).thenReturn("$2a$hash");
        when(userRep.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User saved = service.saveUser(user);

        assertThat(saved.getPassword()).isEqualTo("$2a$hash");
        assertThat(saved.getRoles()).isNotNull().isEmpty();
        verify(passwordEncoder).encode("clair");
    }

    @Test
    void addRoleToUser_refuseUnUtilisateurInconnu() {
        when(userRep.findByUsername("fantome")).thenReturn(null);

        assertThatThrownBy(() -> service.addRoleToUser("fantome", "USER"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fantome");
    }

    @Test
    void addRoleToUser_refuseUnRoleInconnu() {
        when(userRep.findByUsername("admin")).thenReturn(new User(1L, "admin", "x", true, new ArrayList<>()));
        when(roleRep.findByRole("SUPER")).thenReturn(null);

        assertThatThrownBy(() -> service.addRoleToUser("admin", "SUPER"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SUPER");
    }

    @Test
    void addRoleToUser_nAjoutePasDeuxFoisLeMemeRole() {
        Role admin = new Role(1L, "ADMIN");
        User user = new User(1L, "admin", "x", true, new ArrayList<>());
        user.getRoles().add(admin);
        when(userRep.findByUsername("admin")).thenReturn(user);
        when(roleRep.findByRole("ADMIN")).thenReturn(admin);

        service.addRoleToUser("admin", "ADMIN");

        assertThat(user.getRoles()).containsExactly(admin);
    }

    @Test
    void findUserByUsername_delegueAuRepository() {
        User user = new User(1L, "hayder", "x", true, List.of(new Role(2L, "USER")));
        when(userRep.findByUsername("hayder")).thenReturn(user);

        assertThat(service.findUserByUsername("hayder")).isSameAs(user);
    }
}
