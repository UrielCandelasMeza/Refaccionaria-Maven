package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.ProviderModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

/**
 * Capa de servicio para proveedores. El controller no habla con Hibernate directamente.
 */
public class ProviderService {

    private final SessionFactory sessionFactory;

    public ProviderService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ProviderModel> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM ProviderModel ORDER BY name", ProviderModel.class).list();
        }
    }

    public void save(ProviderModel selected, String name, String description) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            if (selected == null) {
                ProviderModel p = new ProviderModel();
                p.setName(name);
                p.setDescription(description);
                session.persist(p);
            } else {
                ProviderModel managed = session.find(ProviderModel.class, selected.getId());
                managed.setName(name);
                managed.setDescription(description);
                session.merge(managed);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void delete(ProviderModel provider) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProviderModel managed = session.find(ProviderModel.class, provider.getId());
            if (managed != null) session.remove(managed);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
