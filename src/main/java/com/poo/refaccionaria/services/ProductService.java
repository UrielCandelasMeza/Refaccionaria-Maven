package com.poo.refaccionaria.services;

import com.poo.refaccionaria.models.ProductModel;
import com.poo.refaccionaria.models.ProviderModel;
import com.poo.refaccionaria.models.id.ProductId;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Capa de servicio para productos. El controller no habla con Hibernate directamente.
 */
public class ProductService {

    private final SessionFactory sessionFactory;

    public ProductService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ProviderModel> findAllProviders() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM ProviderModel ORDER BY name", ProviderModel.class).list();
        }
    }

    public List<ProductModel> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT p FROM ProductModel p JOIN FETCH p.provider ORDER BY p.name",
                    ProductModel.class
            ).list();
        }
    }

    public void save(String productId, ProviderModel provider, String name,
                     BigDecimal price, String description, ProductModel selected) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProviderModel managedProvider = session.find(ProviderModel.class, provider.getId());

            if (selected == null) {
                ProductModel prod = new ProductModel();
                prod.setProductId(productId);
                prod.setProvider(managedProvider);
                prod.setName(name);
                prod.setPrice(price);
                prod.setDescription(description);
                session.persist(prod);
            } else {
                ProductId id = new ProductId(selected.getProductId(), selected.getProvider().getId());
                ProductModel managed = session.find(ProductModel.class, id);
                managed.setName(name);
                managed.setPrice(price);
                managed.setDescription(description);
                session.merge(managed);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void delete(ProductModel selected) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            ProductId id = new ProductId(selected.getProductId(), selected.getProvider().getId());
            ProductModel managed = session.find(ProductModel.class, id);
            if (managed != null) session.remove(managed);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
