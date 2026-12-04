package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.LocationModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

/**
 * Capa de servicio para locaciones. El controller no habla con Hibernate directamente.
 */
public class LocationService {

    private final SessionFactory sessionFactory;

    public LocationService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<LocationModel> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM LocationModel ORDER BY name", LocationModel.class).list();
        }
    }

    public void save(LocationModel selected, String name, String direction) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            if (selected == null) {
                LocationModel loc = new LocationModel();
                loc.setName(name);
                loc.setDirection(direction);
                session.persist(loc);
            } else {
                LocationModel managed = session.find(LocationModel.class, selected.getId());
                managed.setName(name);
                managed.setDirection(direction);
                session.merge(managed);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void delete(LocationModel location) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            LocationModel managed = session.find(LocationModel.class, location.getId());
            if (managed != null) session.remove(managed);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
