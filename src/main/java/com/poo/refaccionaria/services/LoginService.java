package com.poo.refaccionaria.services;

import org.hibernate.SessionFactory;

public class LoginService {
    private final SessionFactory sessionFactory;

    public LoginService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
}
