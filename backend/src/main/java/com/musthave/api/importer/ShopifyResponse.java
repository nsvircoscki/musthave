package com.musthave.api.importer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShopifyResponse(List<ShopifyProduct> products) {}
