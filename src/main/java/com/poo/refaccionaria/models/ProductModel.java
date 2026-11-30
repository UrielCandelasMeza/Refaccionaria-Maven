package com.poo.refaccionaria.models;

import com.poo.refaccionaria.models.id.ProductId;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@IdClass(ProductId.class)
public class ProductModel {

    @Id
    @Column(name = "product_id", length = 36, nullable = false)
    private String productId;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private ProviderModel provider;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 200)
    private String description;

    protected ProductModel() {}

    public ProductModel(String productId, ProviderModel provider, BigDecimal price, String description) {
        this.productId = productId;
        this.provider = provider;
        this.price = price;
        this.description = description;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public ProviderModel getProvider() {
        return provider;
    }

    public void setProvider(ProviderModel provider) {
        this.provider = provider;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}