package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SellersServiceTest {

    private static SessionFactory sessionFactory;
    private static SellersService sellersService;
    private static LoginService loginService;
    private static AdminService adminService;

    @BeforeAll
    static void setUp() {
        sessionFactory = ConfigProvider.getConfigProvider().getSessionFactory();
        sellersService = new SellersService(sessionFactory);
        loginService = new LoginService(sessionFactory);
        adminService = new AdminService(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        ConfigProvider.getConfigProvider().closeSessionFactory();
    }

    @Test
    void crudDeVendedor() {
        String email = "seller-" + UUID.randomUUID() + "@refaccionaria.com";
        String password = "12345678";

        UserModel created = sellersService.create("Juan", "Perez", email, password);
        assertNotNull(created.getId());
        assertEquals(email, created.getEmail());
        assertTrue(created.isActive());

        List<UserModel> sellers = sellersService.findAllSellers();
        assertTrue(sellers.stream().anyMatch(u -> u.getId().equals(created.getId())));

        String updatedEmail = "seller-upd-" + UUID.randomUUID() + "@refaccionaria.com";
        sellersService.update(created.getId(), "Juan Carlos", "Perez", updatedEmail, "");
        UserModel updated = sellersService.findById(created.getId()).orElseThrow();
        assertEquals("Juan Carlos", updated.getName());
        assertEquals(updatedEmail, updated.getEmail());
        assertEquals(password, updated.getPassword()); // password unchanged

        sellersService.toggleActive(created.getId());
        UserModel toggled = sellersService.findById(created.getId()).orElseThrow();
        assertFalse(toggled.isActive());

        sellersService.delete(created.getId());
        assertTrue(sellersService.findById(created.getId()).isEmpty());
    }

    @Test
    void noDebeListarAdminsComoVendedores() {
        String email = "admin-seller-test-" + UUID.randomUUID() + "@refaccionaria.com";
        loginService.register(email, "12345678", "Admin", "Test");
        adminService.registerAdmin(email);

        List<UserModel> sellers = sellersService.findAllSellers();
        assertFalse(sellers.stream().anyMatch(u -> email.equals(u.getEmail())));
    }
}
