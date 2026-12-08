package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.AdminModel;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdminServiceTest {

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
        String email = "admin1@test.com";
        String password = "12345678";

        if (loginService.getUser(email).isEmpty()) {
            loginService.register(email, password, "Admin", "Uno");
        }

        if (!adminService.isAdmin(email)) {
            Optional<AdminModel> created = adminService.registerAdmin(email);
            assertTrue(created.isPresent());
            assertNotNull(created.get().getUser());
            assertEquals(email, created.get().getUser().getEmail());
        }

        assertTrue(loginService.login(email, password));
        assertFalse(loginService.login(email, "wrong"));
        assertTrue(adminService.isAdmin(email));
    }

    @Test
    void shouldReturnEmptyWhenRegisteringNonExistentUser() {
        String missingEmail = "admin.noexiste@test.com";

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
