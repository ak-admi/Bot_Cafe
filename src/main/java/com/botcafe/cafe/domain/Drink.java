package com.botcafe.cafe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "drinks")
public class Drink {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 280)
    private String description;

    @Column(nullable = false, length = 280)
    private String vibe;

    @Column(name = "price_label", nullable = false, length = 40)
    private String priceLabel;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Drink() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getVibe() {
        return vibe;
    }

    public String getPriceLabel() {
        return priceLabel;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
