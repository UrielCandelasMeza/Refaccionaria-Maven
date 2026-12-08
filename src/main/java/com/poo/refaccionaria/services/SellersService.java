package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.AdminModel;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class SellersService {

    private final SessionFactory sessionFactory;

    public SellersService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<UserModel> findAllSellers() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM UserModel u WHERE u.id NOT IN (SELECT a.user.id FROM AdminModel a) ORDER BY u.name, u.lastName",
                    UserModel.class
            ).list();
        }
    }

    public Optional<UserModel> findById(String id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.find(UserModel.class, id));
        }
    }

    public UserModel create(String name, String lastName, String email, String password) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            UserModel existing = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email", UserModel.class)
                    .setParameter("email", email)
                    .uniqueResult();
            if (existing != null) {
                throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
            }

            tx = session.beginTransaction();
            UserModel user = new UserModel();
            user.setName(name);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPassword(password);
            user.setActive(true);
            session.persist(user);
            tx.commit();
            return user;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void update(String id, String name, String lastName, String email, String password) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            UserModel user = session.find(UserModel.class, id);
            if (user == null) {
                throw new IllegalArgumentException("Vendedor no encontrado.");
            }
            if (isAdmin(session, user)) {
                throw new IllegalArgumentException("No se puede editar un usuario administrador desde vendedores.");
            }

            UserModel other = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email AND u.id <> :id", UserModel.class)
                    .setParameter("email", email)
                    .setParameter("id", id)
                    .uniqueResult();
            if (other != null) {
                throw new IllegalArgumentException("Ya existe otro usuario con ese correo.");
            }

            user.setName(name);
            user.setLastName(lastName);
            user.setEmail(email);
            if (password != null && !password.isBlank()) {
                user.setPassword(password);
            }
            session.merge(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void toggleActive(String id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            UserModel user = session.find(UserModel.class, id);
            if (user == null) {
                throw new IllegalArgumentException("Vendedor no encontrado.");
            }
            if (isAdmin(session, user)) {
                throw new IllegalArgumentException("No se puede desactivar un administrador.");
            }
            user.setActive(!user.isActive());
            session.merge(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void delete(String id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            UserModel user = session.find(UserModel.class, id);
            if (user == null) {
                throw new IllegalArgumentException("Vendedor no encontrado.");
            }
            if (isAdmin(session, user)) {
                throw new IllegalArgumentException("No se puede eliminar un administrador.");
            }
            session.remove(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private boolean isAdmin(Session session, UserModel user) {
        AdminModel admin = session.find(AdminModel.class, user.getId());
        return admin != null;
    }
}
