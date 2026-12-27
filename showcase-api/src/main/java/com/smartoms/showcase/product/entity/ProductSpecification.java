package com.smartoms.showcase.product.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

@Embeddable
public class ProductSpecification {

    private String label;

    @Column(name = "spec_value", nullable = false)
    private String value;

    protected ProductSpecification() {
    }

    public ProductSpecification(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() { return label; }
    public String getValue() { return value; }
}
