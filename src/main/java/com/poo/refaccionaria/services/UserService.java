package com.poo.refaccionaria.services;

import org.hibernate.SessionFactory;

public class UserService {

    private final SessionFactory sessionFactory;

    public UserService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
}
