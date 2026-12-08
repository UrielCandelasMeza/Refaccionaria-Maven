package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.ProviderModel;
import com.poo.refaccionaria.models.id.ProductId;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {

    private static SessionFactory sessionFactory;
    private static InventoryService inventoryService;

    @BeforeAll
    static void setUp() {
        sessionFactory = ConfigProvider.getConfigProvider().getSessionFactory();
        inventoryService = new InventoryService(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        ConfigProvider.getConfigProvider().closeSessionFactory();
    }

    @Test
    void crudDeInventario() {
        ProviderModel provider = findOrCreateProvider("Proveedor Inv 1");
        LocationModel location = findOrCreateLocation("Bodega Inv 1");
        ProductModel product = findOrCreateProduct("SKU-INV-001", provider, "Filtro Inv 1", new BigDecimal("199.99"));

        deleteInventoryIfExists(product, location);

        inventoryService.save(product, location, 10, null);

        List<ProductInventoryModel> all = inventoryService.findAll();
        ProductInventoryModel row = all.stream()
                .filter(i -> i.getProduct().getProductId().equals("SKU-INV-001")
                        && i.getLocation().getId().equals(location.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(10, row.getAmount());
        assertEquals("Filtro Inv 1", row.getProduct().getName());
        assertEquals(provider.getName(), row.getProduct().getProvider().getName());

        inventoryService.save(product, location, 25, row);
        ProductInventoryModel updated = inventoryService.findAll().stream()
                .filter(i -> i.getId().equals(row.getId()))
                .findFirst()
                .orElseThrow();
        assertEquals(25, updated.getAmount());

        inventoryService.delete(updated);
        boolean exists = inventoryService.findAll().stream().anyMatch(i -> i.getId().equals(row.getId()));
        assertFalse(exists);
    }

    @Test
    void noPermiteCantidadNegativa() {
        ProviderModel provider = findOrCreateProvider("Proveedor Inv 2");
        LocationModel location = findOrCreateLocation("Bodega Inv 2");
        ProductModel product = findOrCreateProduct("SKU-INV-002", provider, "Aceite Inv 2", new BigDecimal("99.00"));

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.save(product, location, -1, null));
    }

    private ProviderModel findOrCreateProvider(String name) {
        try (Session session = sessionFactory.openSession()) {
            ProviderModel existing = session.createQuery(
                            "FROM ProviderModel p WHERE p.name = :name", ProviderModel.class)
                    .setParameter("name", name)
                    .setMaxResults(1)
                    .uniqueResult();
            if (existing != null) return existing;
        }
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProviderModel p = new ProviderModel();
            p.setName(name);
            p.setDescription("desc");
            session.persist(p);
            tx.commit();
            return p;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private LocationModel findOrCreateLocation(String name) {
        try (Session session = sessionFactory.openSession()) {
            LocationModel existing = session.createQuery(
                            "FROM LocationModel l WHERE l.name = :name", LocationModel.class)
                    .setParameter("name", name)
                    .setMaxResults(1)
                    .uniqueResult();
            if (existing != null) return existing;
        }
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            LocationModel l = new LocationModel();
            l.setName(name);
            l.setDirection("Calle 1");
            session.persist(l);
            tx.commit();
            return l;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private ProductModel findOrCreateProduct(String sku, ProviderModel provider, String name, BigDecimal price) {
        try (Session session = sessionFactory.openSession()) {
            ProductModel existing = session.find(ProductModel.class, new ProductId(sku, provider.getId()));
            if (existing != null) return existing;
        }
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProviderModel managedProvider = session.find(ProviderModel.class, provider.getId());
            ProductModel p = new ProductModel();
            p.setProductId(sku);
            p.setProvider(managedProvider);
            p.setName(name);
            p.setPrice(price);
            p.setDescription("desc");
            session.persist(p);
            tx.commit();
            return p;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private void deleteInventoryIfExists(ProductModel product, LocationModel location) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProductInventoryModel existing = session.createQuery(
                            "SELECT i FROM ProductInventoryModel i " +
                                    "WHERE i.product.productId = :productId " +
                                    "AND i.product.provider.id = :providerId " +
                                    "AND i.location.id = :locationId",
                            ProductInventoryModel.class)
                    .setParameter("productId", product.getProductId())
                    .setParameter("providerId", product.getProvider().getId())
                    .setParameter("locationId", location.getId())
                    .uniqueResult();
            if (existing != null) {
                session.remove(existing);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
