package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.Drink;
import com.fasterxml.jackson.annotation.JsonProperty;

public record DrinkResponse(
        String id,
        String name,
        String description,
        String vibe,
        @JsonProperty("price_label") String priceLabel
) {
    public static DrinkResponse from(Drink drink) {
        return new DrinkResponse(
                drink.getId(),
                drink.getName(),
                drink.getDescription(),
                drink.getVibe(),
                drink.getPriceLabel()
        );
    }
}
