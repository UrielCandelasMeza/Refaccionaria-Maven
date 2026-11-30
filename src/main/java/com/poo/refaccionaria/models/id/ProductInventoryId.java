package com.poo.refaccionaria.models.id;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

public class ProductInventoryId implements Serializable {

    private String productId;
    private String locationId;

    protected ProductInventoryId() {}

    public ProductInventoryId(String productId, String locationId) {
        this();
        this.productId = productId;
        this.locationId = locationId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductInventoryId that)) return false;

        return Objects.equals(productId, that.productId) &&
                Objects.equals(locationId, that.locationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.productId, this.locationId);
    }
}
