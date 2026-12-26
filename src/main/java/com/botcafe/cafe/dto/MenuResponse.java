package com.botcafe.cafe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record MenuResponse(
        @JsonProperty("cafe_name") String cafeName,
        @JsonProperty("house_rules") List<String> houseRules,
        List<DrinkResponse> drinks
) {
}
