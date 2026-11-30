package com.poo.refaccionaria.models.id;

import java.io.Serializable;
import java.util.Objects;

public class ProductId implements Serializable {

    private String productId;
    private String provider;

    protected ProductId() {}

    public ProductId(String productId, String provider) {
        this.productId = productId;
        this.provider = provider;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductId that)) return false;
        return Objects.equals(productId, that.productId) &&
                Objects.equals(provider, that.provider);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, provider);
    }
}