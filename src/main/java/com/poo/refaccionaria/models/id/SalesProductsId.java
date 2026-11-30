package com.poo.refaccionaria.models.id;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

public class SalesProductsId implements Serializable {

    private String saleId;
    private String productId;

    protected SalesProductsId() {}

    public SalesProductsId(String saleId, String productId) {
        this();
        this.saleId = saleId;
        this.productId = productId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SalesProductsId that)) return false;

        return Objects.equals(saleId, that.saleId) &&
                Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.saleId, this.productId);
    }
}
