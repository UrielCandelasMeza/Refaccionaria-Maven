package com.poo.refaccionaria.models;


import com.poo.refaccionaria.models.id.SalesProductsId;
import jakarta.persistence.*;

@Entity
@Table(name = "sales_products")
@IdClass(SalesProductsId.class)
public class SalesProductsModel {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private SalesModel saleId;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductModel productId;

    @Column(nullable = false)
    private int amount;

    public SalesProductsModel() {
    }

    public SalesProductsModel(SalesModel saleId, ProductModel productId, int amount) {
        this.saleId = saleId;
        this.productId = productId;
        this.amount = amount;
    }

    public SalesModel getSaleId() {
        return saleId;
    }

    public void setSaleId(SalesModel saleId) {
        this.saleId = saleId;
    }

    public ProductModel getProductId() {
        return productId;
    }

    public void setProductId(ProductModel productId) {
        this.productId = productId;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
