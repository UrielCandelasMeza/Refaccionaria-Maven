package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.AdminModel;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;

public class AdminService {

    private final SessionFactory sessionFactory;

    public AdminService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public boolean isAdmin(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        try(Session session = sessionFactory.openSession()) {
            UserModel userFound = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email",
                            UserModel.class)
                    .setParameter("email", email)
                    .uniqueResult();

            if (userFound == null) {
                return false;
            }

            AdminModel admin = session.find(AdminModel.class, userFound.getId());

            return admin != null;
        }
    }


    public Optional<AdminModel> registerAdmin(String email) {
        Transaction tx = null;
        try(Session session = sessionFactory.openSession()) {
            UserModel userFound = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email",
                            UserModel.class)
                    .setParameter("email", email)
                    .uniqueResult();

            if(userFound == null) {
                return Optional.empty();
            }

            tx = session.beginTransaction();

            AdminModel newAdmin = new AdminModel();
            newAdmin.setUser(userFound);

            session.persist(newAdmin);
            tx.commit();

            return Optional.of(newAdmin);

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

}
