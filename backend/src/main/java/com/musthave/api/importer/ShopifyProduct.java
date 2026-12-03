package com.musthave.api.importer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShopifyProduct(Long id, String title, String handle, List<Variant> variants, List<Image> images) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Variant(String price) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Image(String src) {}
}
