package com.poo.refaccionaria.services;

import com.poo.refaccionaria.config.ConfigProvider;
import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.ProviderModel;
import com.poo.refaccionaria.models.SalesModel;
import com.poo.refaccionaria.models.SalesProductsModel;
import com.poo.refaccionaria.models.UserModel;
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
        ProviderModel provider = createProvider("Proveedor Venta " + UUID.randomUUID());
        LocationModel location = createLocation("Sucursal " + UUID.randomUUID());
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8);
        ProductModel product = createProduct(sku, provider, "Bujia " + sku, new BigDecimal("100.00"));
        UserModel seller = createUser("Vendedor", "Ventas", "seller-sale-" + UUID.randomUUID() + "@refaccionaria.com");

        // crear inventario para que se descuente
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
        assertEquals(sku, details.get(0).getProduct().getProductId());
        assertEquals(0, new BigDecimal("100.00").compareTo(details.get(0).getUnitPrice()));

        // inventario descontado
        ProductInventoryModel inv = inventoryService.findAll().stream()
                .filter(i -> i.getProduct().getProductId().equals(sku) && i.getLocation().getId().equals(location.getId()))
                .findFirst().orElseThrow();
        assertEquals(8, inv.getAmount());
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

    private UserModel createUser(String name, String lastName, String email) {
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
}
