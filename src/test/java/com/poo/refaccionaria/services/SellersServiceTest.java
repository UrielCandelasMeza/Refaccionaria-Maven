package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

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
        String email = "vendedor1@test.com";
        String updatedEmail = "vendedor1.editado@test.com";
        String password = "12345678";

        deleteUserByEmail(email);
        deleteUserByEmail(updatedEmail);

        UserModel created = sellersService.create("Juan", "Perez", email, password);
        assertNotNull(created.getId());
        assertEquals(email, created.getEmail());
        assertTrue(created.isActive());

        List<UserModel> sellers = sellersService.findAllSellers();
        assertTrue(sellers.stream().anyMatch(u -> u.getId().equals(created.getId())));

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
        String email = "admin.vendedores@test.com";

        if (loginService.getUser(email).isEmpty()) {
            loginService.register(email, "12345678", "Admin", "Vendedores");
        }
        if (!adminService.isAdmin(email)) {
            adminService.registerAdmin(email);
        }

        List<UserModel> sellers = sellersService.findAllSellers();
        assertFalse(sellers.stream().anyMatch(u -> email.equals(u.getEmail())));
    }

    private void deleteUserByEmail(String email) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            UserModel user = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email", UserModel.class)
                    .setParameter("email", email)
                    .uniqueResult();
            if (user != null) {
                // eliminar admin si existe
                Object admin = session.find(com.poo.refaccionaria.models.AdminModel.class, user.getId());
                if (admin != null) {
                    session.remove(admin);
                }
                session.remove(user);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            // si hay FK (ventas) lo dejamos existir; el test usará otro flujo
        }
    }
}
