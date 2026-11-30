package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {

    private static SessionFactory sessionFactory;
    private static LoginService loginService;

    @BeforeAll
    static void setUp() {
        sessionFactory = ConfigProvider.getConfigProvider().getSessionFactory();
        loginService = new LoginService(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        ConfigProvider.getConfigProvider().closeSessionFactory();
    }

    @Test
    void deberiaRegistrarYAutenticarUsuario() {
        String email = "admin@refaccionaria.com";
        String password = "secret123";

        Optional<UserModel> creado = loginService.register(email, password, "Uriel", "Candelas");

        assertTrue(creado.isPresent());
        assertEquals(email, creado.get().getEmail());
        assertTrue(loginService.login(email, password));
        assertFalse(loginService.login(email, "wrong"));
    }
}