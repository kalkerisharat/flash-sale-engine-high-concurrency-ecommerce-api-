package com.example.Backend.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    private Long productId;

    private String productName;

    private Integer stockCount;

    // THIS IS THE MAGIC.
    // If two threads try to update the exact same version,
    // Hibernate will throw an OptimisticLockException.
    @Version
    private Integer version;

    // Constructors
    public Inventory() {}

    public Inventory(Long productId, String productName, Integer stockCount) {
        this.productId = productId;
        this.productName = productName;
        this.stockCount = stockCount;
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getStockCount() { return stockCount; }
    public void setStockCount(Integer stockCount) { this.stockCount = stockCount; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}