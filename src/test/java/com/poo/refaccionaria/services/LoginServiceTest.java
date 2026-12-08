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
        String email = "user@refaccionaria.com";
        String password = "12345678";

        Optional<UserModel> userFound = loginService.getUser(email);

        if(userFound.isPresent()) {
            assertEquals(email, userFound.get().getEmail());
            assertTrue(loginService.login(email, password));
            assertFalse(loginService.login(email, "wrong"));
            return;
        }

        Optional<UserModel> creado = loginService.register(email, password, "Usuario", "Uno");

        assertTrue(creado.isPresent());
        assertEquals(email, creado.get().getEmail());
        assertTrue(loginService.login(email, password));
        assertFalse(loginService.login(email, "wrong"));
    }


}