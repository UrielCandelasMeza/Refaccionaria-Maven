package com.poo.refaccionaria.models;


import com.poo.refaccionaria.models.id.ProductInventoryId;
import jakarta.persistence.*;

import java.math.BigInteger;

@Entity
@Table(name = "product_inventory")
@IdClass(ProductInventoryId.class)
public class ProductInventoryModel {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductModel productId;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationModel location;

    @Column(nullable = false)
    private BigInteger amount;

    public ProductInventoryModel() {
    }

    public ProductInventoryModel(ProductModel productId, LocationModel location, BigInteger amount) {
        this.productId = productId;
        this.location = location;
        this.amount = amount;
    }

    public ProductModel getProductId() {
        return productId;
    }

    public void setProductId(ProductModel productId) {
        this.productId = productId;
    }

    public LocationModel getLocation() {
        return location;
    }

    public void setLocation(LocationModel location) {
        this.location = location;
    }

    public BigInteger getAmount() {
        return amount;
    }

    public void setAmount(BigInteger amount) {
        this.amount = amount;
    }
}
