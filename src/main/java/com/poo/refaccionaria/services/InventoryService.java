package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.id.ProductId;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class InventoryService {

    private final SessionFactory sessionFactory;

    public InventoryService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ProductInventoryModel> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT i FROM ProductInventoryModel i " +
                            "JOIN FETCH i.product p " +
                            "JOIN FETCH p.provider " +
                            "JOIN FETCH i.location " +
                            "ORDER BY p.name, i.location.name",
                    ProductInventoryModel.class
            ).list();
        }
    }

    public List<ProductModel> findAllProducts() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT p FROM ProductModel p JOIN FETCH p.provider ORDER BY p.name",
                    ProductModel.class
            ).list();
        }
    }

    public List<LocationModel> findAllLocations() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM LocationModel ORDER BY name", LocationModel.class).list();
        }
    }

    public void save(ProductModel product, LocationModel location, int amount, ProductInventoryModel selected) {
        if (product == null) throw new IllegalArgumentException("Selecciona un producto.");
        if (location == null) throw new IllegalArgumentException("Selecciona una ubicación.");
        if (amount < 0) throw new IllegalArgumentException("La cantidad no puede ser negativa.");

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            ProductModel managedProduct = session.find(ProductModel.class,
                    new ProductId(product.getProductId(), product.getProvider().getId()));
            LocationModel managedLocation = session.find(LocationModel.class, location.getId());
            if (managedProduct == null) throw new IllegalArgumentException("Producto no encontrado.");
            if (managedLocation == null) throw new IllegalArgumentException("Ubicación no encontrada.");

            if (selected == null) {
                ProductInventoryModel existing = findByProductAndLocation(session, managedProduct, managedLocation);
                if (existing != null) {
                    throw new IllegalArgumentException("Ya existe inventario para ese producto en esa ubicación. Usa editar.");
                }
                ProductInventoryModel row = new ProductInventoryModel(managedProduct, managedLocation, amount);
                session.persist(row);
            } else {
                ProductInventoryModel managed = session.find(ProductInventoryModel.class, selected.getId());
                if (managed == null) throw new IllegalArgumentException("Registro de inventario no encontrado.");

                // Si cambió producto/ubicación, validar que no choque con otro registro
                boolean sameKey = managed.getProduct().getProductId().equals(managedProduct.getProductId())
                        && managed.getProduct().getProvider().getId().equals(managedProduct.getProvider().getId())
                        && managed.getLocation().getId().equals(managedLocation.getId());
                if (!sameKey) {
                    ProductInventoryModel conflict = findByProductAndLocation(session, managedProduct, managedLocation);
                    if (conflict != null && !conflict.getId().equals(managed.getId())) {
                        throw new IllegalArgumentException("Ya existe inventario para ese producto en esa ubicación.");
                    }
                }

                managed.setProduct(managedProduct);
                managed.setLocation(managedLocation);
                managed.setAmount(amount);
                session.merge(managed);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void delete(ProductInventoryModel selected) {
        if (selected == null) throw new IllegalArgumentException("Selecciona un registro de inventario.");
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProductInventoryModel managed = session.find(ProductInventoryModel.class, selected.getId());
            if (managed != null) {
                session.remove(managed);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private ProductInventoryModel findByProductAndLocation(Session session, ProductModel product, LocationModel location) {
        return session.createQuery(
                        "SELECT i FROM ProductInventoryModel i " +
                                "WHERE i.product.productId = :productId " +
                                "AND i.product.provider.id = :providerId " +
                                "AND i.location.id = :locationId",
                        ProductInventoryModel.class)
                .setParameter("productId", product.getProductId())
                .setParameter("providerId", product.getProvider().getId())
                .setParameter("locationId", location.getId())
                .uniqueResult();
    }
}
