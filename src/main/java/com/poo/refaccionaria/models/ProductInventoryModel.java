package com.poo.refaccionaria.models;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(
        name = "product_inventory",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inventory_product_location",
                columnNames = {"product_id", "provider_id", "location_id"}
        )
)
public class ProductInventoryModel {

    @Id
    @UuidGenerator
    @Column(nullable = false, length = 36, updatable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name = "product_id", referencedColumnName = "product_id", nullable = false),
            @JoinColumn(name = "provider_id", referencedColumnName = "provider_id", nullable = false)
    })
    private ProductModel product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationModel location;

    @Column(nullable = false)
    private int amount;

    public ProductInventoryModel() {
    }

    public ProductInventoryModel(ProductModel product, LocationModel location, int amount) {
        this.product = product;
        this.location = location;
        this.amount = amount;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ProductModel getProduct() {
        return product;
    }

    public void setProduct(ProductModel product) {
        this.product = product;
    }

    public LocationModel getLocation() {
        return location;
    }

    public void setLocation(LocationModel location) {
        this.location = location;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
