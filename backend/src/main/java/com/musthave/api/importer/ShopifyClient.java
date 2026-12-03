package com.musthave.api.importer;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;

@Component
public class ShopifyClient {
    private final RestClient restClient = RestClient.builder()
            .defaultHeader("User-Agent", "MustHave/1.0 (projeto estudantil)")
            .build();

    public List<ShopifyProduct> fetchProducts(String storeUrl, int page) {
        ShopifyResponse response = restClient.get()
                .uri(storeUrl + "/products.json?limit=250&page={page}", page)
                .retrieve()
                .body(ShopifyResponse.class);
        return response != null ? response.products() : List.of();
    }
}
