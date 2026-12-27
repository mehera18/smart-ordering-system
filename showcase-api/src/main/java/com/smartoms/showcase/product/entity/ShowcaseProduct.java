package com.smartoms.showcase.product.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "showcase_products", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
public class ShowcaseProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 1000)
    private String imageUrl;

    @Column(length = 30)
    private String imageColor;

    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal rating;

    @Column(nullable = false)
    private Integer reviewCount;

    @Column(length = 40)
    private String badge;

    @Column(nullable = false)
    private boolean featured;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "showcase_product_specifications", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "display_order")
    private List<ProductSpecification> specifications = new ArrayList<>();

    protected ShowcaseProduct() {
    }

    public ShowcaseProduct(String name, String description, BigDecimal price, Integer quantity,
                           String category, String imageUrl, String imageColor, BigDecimal rating,
                           Integer reviewCount, String badge, boolean featured,
                           List<ProductSpecification> specifications) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
        this.imageUrl = imageUrl;
        this.imageColor = imageColor;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.badge = badge;
        this.featured = featured;
        this.specifications = new ArrayList<>(specifications);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }
    public String getImageColor() { return imageColor; }
    public BigDecimal getRating() { return rating; }
    public Integer getReviewCount() { return reviewCount; }
    public String getBadge() { return badge; }
    public boolean isFeatured() { return featured; }
    public List<ProductSpecification> getSpecifications() { return specifications; }
}
