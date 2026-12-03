package com.musthave.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties("musthave")
public record StoreProperties(List<Store> stores) {
    public record Store(String name, String url, String currency) {}
}
