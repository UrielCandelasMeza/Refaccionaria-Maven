package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.ProductModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;

public class SellerPosService {

    private final SessionFactory sessionFactory;

    public SellerPosService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ProductModel> findAllProducts() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT p FROM ProductModel p JOIN FETCH p.provider ORDER BY p.name",
                    ProductModel.class
            ).list();
        }
    }

    public List<ProductModel> searchProducts(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        try (Session session = sessionFactory.openSession()) {
            if (q.isEmpty()) {
                return session.createQuery(
                        "SELECT p FROM ProductModel p JOIN FETCH p.provider ORDER BY p.name",
                        ProductModel.class
                ).list();
            }
            return session.createQuery(
                    "SELECT p FROM ProductModel p JOIN FETCH p.provider " +
                            "WHERE lower(p.productId) LIKE :q OR lower(p.name) LIKE :q " +
                            "ORDER BY p.name",
                    ProductModel.class
            ).setParameter("q", "%" + q + "%").list();
        }
    }
}
