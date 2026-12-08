package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.ProviderModel;
import com.poo.refaccionaria.models.SalesModel;
import com.poo.refaccionaria.models.SalesProductsModel;
import com.poo.refaccionaria.models.UserModel;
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

class SalesServiceTest {

    private static SessionFactory sessionFactory;
    private static SalesService salesService;
    private static InventoryService inventoryService;

    @BeforeAll
    static void setUp() {
        sessionFactory = ConfigProvider.getConfigProvider().getSessionFactory();
        salesService = new SalesService(sessionFactory);
        inventoryService = new InventoryService(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        ConfigProvider.getConfigProvider().closeSessionFactory();
    }

    @Test
    void creaYConsultaVentaConDetalle() {
        ProviderModel provider = findOrCreateProvider("Proveedor Venta 1");
        LocationModel location = findOrCreateLocation("Sucursal Venta 1");
        ProductModel product = findOrCreateProduct("SKU-VENTA-001", provider, "Bujia Venta 1", new BigDecimal("100.00"));
        UserModel seller = findOrCreateUser("Vendedor", "Ventas", "vendedor.ventas@test.com");

        // preparar inventario con cantidad conocida
        deleteInventoryIfExists(product, location);
        inventoryService.save(product, location, 10, null);

        SalesModel sale = salesService.createSale(
                location,
                seller,
                "Efectivo",
                List.of(new SalesService.SaleLineRequest(product, 2))
        );

        assertNotNull(sale.getId());
        assertEquals("Efectivo", sale.getPaymentMethod());
        assertEquals(0, new BigDecimal("200.00").compareTo(sale.getSubtotal()));
        assertEquals(0, new BigDecimal("32.00").compareTo(sale.getTax()));
        assertEquals(0, new BigDecimal("232.00").compareTo(sale.getTotal()));

        List<SalesModel> all = salesService.findAll();
        assertTrue(all.stream().anyMatch(s -> s.getId().equals(sale.getId())));

        List<SalesProductsModel> details = salesService.findDetails(sale.getId());
        assertEquals(1, details.size());
        assertEquals(2, details.get(0).getAmount());
        assertEquals("SKU-VENTA-001", details.get(0).getProduct().getProductId());
        assertEquals(0, new BigDecimal("100.00").compareTo(details.get(0).getUnitPrice()));

        // inventario descontado
        ProductInventoryModel inv = inventoryService.findAll().stream()
                .filter(i -> i.getProduct().getProductId().equals("SKU-VENTA-001") && i.getLocation().getId().equals(location.getId()))
                .findFirst().orElseThrow();
        assertEquals(8, inv.getAmount());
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

    private UserModel findOrCreateUser(String name, String lastName, String email) {
        try (Session session = sessionFactory.openSession()) {
            UserModel existing = session.createQuery(
                            "FROM UserModel u WHERE u.email = :email", UserModel.class)
                    .setParameter("email", email)
                    .uniqueResult();
            if (existing != null) return existing;
        }
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            UserModel u = new UserModel();
            u.setName(name);
            u.setLastName(lastName);
            u.setEmail(email);
            u.setPassword("12345678");
            u.setActive(true);
            session.persist(u);
            tx.commit();
            return u;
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
