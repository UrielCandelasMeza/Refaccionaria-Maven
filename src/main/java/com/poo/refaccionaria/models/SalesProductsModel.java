package com.poo.refaccionaria.models;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Table(
        name = "sales_products",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_sale_product",
                columnNames = {"sale_id", "product_id", "provider_id"}
        )
)
public class SalesProductsModel {

    @Id
    @UuidGenerator
    @Column(nullable = false, length = 36, updatable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private SalesModel sale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name = "product_id", referencedColumnName = "product_id", nullable = false),
            @JoinColumn(name = "provider_id", referencedColumnName = "provider_id", nullable = false)
    })
    private ProductModel product;

    @Column(nullable = false)
    private int amount;

    @Column(name = "unit_price", precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    public SalesProductsModel() {
    }

    public SalesProductsModel(SalesModel sale, ProductModel product, int amount, BigDecimal unitPrice, BigDecimal subtotal) {
        this.sale = sale;
        this.product = product;
        this.amount = amount;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SalesModel getSale() {
        return sale;
    }

    public void setSale(SalesModel sale) {
        this.sale = sale;
    }

    public ProductModel getProduct() {
        return product;
    }

    public void setProduct(ProductModel product) {
        this.product = product;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
