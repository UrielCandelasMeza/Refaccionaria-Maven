package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.ProviderModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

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
        ProviderModel provider = createProvider("Proveedor Inv " + UUID.randomUUID());
        LocationModel location = createLocation("Bodega " + UUID.randomUUID());
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8);
        ProductModel product = createProduct(sku, provider, "Filtro " + sku, new BigDecimal("199.99"));

        inventoryService.save(product, location, 10, null);

        List<ProductInventoryModel> all = inventoryService.findAll();
        ProductInventoryModel row = all.stream()
                .filter(i -> i.getProduct().getProductId().equals(sku)
                        && i.getLocation().getId().equals(location.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(10, row.getAmount());
        assertEquals("Filtro " + sku, row.getProduct().getName());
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
        ProviderModel provider = createProvider("Proveedor Neg " + UUID.randomUUID());
        LocationModel location = createLocation("Bodega Neg " + UUID.randomUUID());
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8);
        ProductModel product = createProduct(sku, provider, "Aceite " + sku, new BigDecimal("99.00"));

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.save(product, location, -1, null));
    }

    private ProviderModel createProvider(String name) {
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

    private LocationModel createLocation(String name) {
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

    private ProductModel createProduct(String sku, ProviderModel provider, String name, BigDecimal price) {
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
}
