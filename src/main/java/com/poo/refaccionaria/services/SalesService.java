package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.LocationModel;
import com.poo.refaccionaria.models.ProductInventoryModel;
import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.SalesModel;
import com.poo.refaccionaria.models.SalesProductsModel;
import com.poo.refaccionaria.models.UserModel;
import com.poo.refaccionaria.models.id.ProductId;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class SalesService {

    private final SessionFactory sessionFactory;

    public SalesService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<SalesModel> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT s FROM SalesModel s " +
                            "JOIN FETCH s.location " +
                            "LEFT JOIN FETCH s.seller " +
                            "ORDER BY s.dateTime DESC",
                    SalesModel.class
            ).list();
        }
    }

    public List<SalesProductsModel> findDetails(String saleId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT sp FROM SalesProductsModel sp " +
                            "JOIN FETCH sp.product p " +
                            "JOIN FETCH p.provider " +
                            "WHERE sp.sale.id = :saleId " +
                            "ORDER BY p.name",
                    SalesProductsModel.class
            ).setParameter("saleId", saleId).list();
        }
    }

    public SalesModel findById(String saleId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT s FROM SalesModel s " +
                            "JOIN FETCH s.location " +
                            "LEFT JOIN FETCH s.seller " +
                            "WHERE s.id = :saleId",
                    SalesModel.class
            ).setParameter("saleId", saleId).uniqueResult();
        }
    }

    public SalesModel createSale(LocationModel location, UserModel seller, String paymentMethod, List<SaleLineRequest> lines) {
        if (location == null) throw new IllegalArgumentException("Selecciona una ubicación.");
        if (lines == null || lines.isEmpty()) throw new IllegalArgumentException("La venta debe tener al menos un producto.");
        if (paymentMethod == null || paymentMethod.isBlank()) throw new IllegalArgumentException("Selecciona un método de pago.");

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            LocationModel managedLocation = session.find(LocationModel.class, location.getId());
            if (managedLocation == null) throw new IllegalArgumentException("Ubicación no encontrada.");

            UserModel managedSeller = null;
            if (seller != null && seller.getId() != null) {
                managedSeller = session.find(UserModel.class, seller.getId());
            }

            BigDecimal subtotal = BigDecimal.ZERO;
            for (SaleLineRequest line : lines) {
                if (line.quantity() <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
                ProductModel managedProduct = session.find(ProductModel.class,
                        new ProductId(line.product().getProductId(), line.product().getProvider().getId()));
                if (managedProduct == null) throw new IllegalArgumentException("Producto no encontrado: " + line.product().getProductId());

                BigDecimal unitPrice = managedProduct.getPrice();
                subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(line.quantity())));

                // Descontar inventario si existe registro para esa ubicación
                ProductInventoryModel inv = session.createQuery(
                                "SELECT i FROM ProductInventoryModel i " +
                                        "WHERE i.product.productId = :productId " +
                                        "AND i.product.provider.id = :providerId " +
                                        "AND i.location.id = :locationId",
                                ProductInventoryModel.class)
                        .setParameter("productId", managedProduct.getProductId())
                        .setParameter("providerId", managedProduct.getProvider().getId())
                        .setParameter("locationId", managedLocation.getId())
                        .uniqueResult();
                if (inv != null) {
                    if (inv.getAmount() < line.quantity()) {
                        throw new IllegalArgumentException("Stock insuficiente para " + managedProduct.getName() + " en " + managedLocation.getName());
                    }
                    inv.setAmount(inv.getAmount() - line.quantity());
                    session.merge(inv);
                }
            }

            BigDecimal tax = subtotal.multiply(new BigDecimal("0.16"));
            BigDecimal total = subtotal.add(tax);

            SalesModel sale = new SalesModel(Instant.now(), managedLocation, managedSeller, paymentMethod, subtotal, tax, total);
            session.persist(sale);

            for (SaleLineRequest line : lines) {
                ProductModel managedProduct = session.find(ProductModel.class,
                        new ProductId(line.product().getProductId(), line.product().getProvider().getId()));
                BigDecimal unitPrice = managedProduct.getPrice();
                BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(line.quantity()));
                SalesProductsModel detail = new SalesProductsModel(sale, managedProduct, line.quantity(), unitPrice, lineSubtotal);
                session.persist(detail);
            }

            tx.commit();
            return sale;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public record SaleLineRequest(ProductModel product, int quantity) {}
}
