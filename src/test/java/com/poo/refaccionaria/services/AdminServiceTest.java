package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.AdminModel;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AdminServiceIntegrationTest {

    private static SessionFactory sessionFactory;
    private static LoginService loginService;
    private static AdminService adminService;

    @BeforeAll
    static void setUp() {
        sessionFactory = ConfigProvider.getConfigProvider().getSessionFactory();
        loginService = new LoginService(sessionFactory);
        adminService = new AdminService(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        if (ConfigProvider.getConfigProvider() != null) {
            ConfigProvider.getConfigProvider().closeSessionFactory();
        }
    }

    @Test
    void shouldRegisterNewAdminAndValidateCredentials() {
        String email = "admin_" + UUID.randomUUID() + "@refaccionaria.com";
        String password = "12345678";

        loginService.register(email, password, "Admin", "Uno");

        Optional<AdminModel> created = adminService.registerAdmin(email);

        assertTrue(created.isPresent());
        assertNotNull(created.get().getUser());
        assertEquals(email, created.get().getUser().getEmail());
        assertTrue(loginService.login(email, password));
        assertFalse(loginService.login(email, "wrong"));
        assertTrue(adminService.isAdmin(email));
    }

    @Test
    void shouldReturnEmptyWhenRegisteringNonExistentUser() {
        String missingEmail = "missing_" + UUID.randomUUID() + "@refaccionaria.com";

        Optional<AdminModel> created = adminService.registerAdmin(missingEmail);

        assertTrue(created.isEmpty());
        assertFalse(adminService.isAdmin(missingEmail));
    }

    @Test
    void isAdmin_shouldReturnFalseForNullOrBlankEmail() {
        assertFalse(adminService.isAdmin(null));
        assertFalse(adminService.isAdmin(""));
        assertFalse(adminService.isAdmin("   "));
    }
}