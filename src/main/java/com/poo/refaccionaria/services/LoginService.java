package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.AdminModel;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;

public class LoginService {
    private final SessionFactory sessionFactory;

    public LoginService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public boolean login(String email, String password) {
        try(Session session = sessionFactory.openSession()) {
            UserModel userFound = session.createQuery(
                "FROM UserModel u WHERE u.email = :email",
                UserModel.class)
                .setParameter("email", email)
                .uniqueResult();

            return userFound != null && userFound.getPassword().equals(password);
        }
    }

    public Optional<UserModel> register(String email, String password, String name, String lastName){
        Transaction tx = null;
        try(Session session = sessionFactory.openSession()) {
            UserModel userFound = session.createQuery(
                "FROM UserModel u WHERE u.email = :email",
                UserModel.class)
                .setParameter("email", email)
                .uniqueResult();

            if(userFound != null) {
                return Optional.empty();
            }

            tx = session.beginTransaction();

            UserModel newUser = new UserModel();
            newUser.setName(name);
            newUser.setLastName(lastName);
            newUser.setEmail(email);
            newUser.setPassword(password);

            session.persist(newUser);
            tx.commit();

            return Optional.of(newUser);
        }catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public Optional<UserModel> getUser(String email) {
        try(Session session = sessionFactory.openSession()) {
            UserModel userFound = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email",
                            UserModel.class)
                    .setParameter("email", email)
                    .uniqueResult();

            if(userFound == null) {
                return Optional.empty();
            }

            return Optional.of(userFound);
         }
    }
}
