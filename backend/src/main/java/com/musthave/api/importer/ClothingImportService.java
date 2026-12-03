package com.musthave.api.importer;

import com.musthave.api.config.StoreProperties;
import com.musthave.api.config.StoreProperties.Store;
import com.musthave.api.entity.Category;
import com.musthave.api.entity.Clothing;
import com.musthave.api.repository.ClothingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@ConditionalOnBooleanProperty(name = "musthave.import.enabled", matchIfMissing = true)
public class ClothingImportService {
    private static final Logger log = LoggerFactory.getLogger(ClothingImportService.class);
    private static final int MAX_PAGES = 4;

    private final ShopifyClient client;
    private final ClothingRepository repository;
    private final StoreProperties properties;

    public ClothingImportService(ShopifyClient client, ClothingRepository repository, StoreProperties properties) {
        this.client = client;
        this.repository = repository;
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 4 * * *")
    public void importAll() {
        for (Store store : properties.stores()) {
            try {
                log.info("{}: {} roupas importadas", store.name(), importStore(store));
            } catch (RestClientException e) {
                log.warn("Falha ao importar {}: {}", store.name(), e.getMessage());
            }
        }
    }

    private int importStore(Store store) {
        int total = 0;
        for (int page = 1; page <= MAX_PAGES; page++) {
            List<ShopifyProduct> products = client.fetchProducts(store.url(), page);
            if (products.isEmpty()) {
                break;
            }
            for (ShopifyProduct product : products) {
                if (save(store, product)) {
                    total++;
                }
            }
        }
        return total;
    }

    private boolean save(Store store, ShopifyProduct product) {
        Optional<Category> category = CategoryMapper.fromTitle(product.title());
        if (category.isEmpty() || product.variants().isEmpty() || product.images().isEmpty()) {
            return false;
        }

        String externalId = product.id().toString();
        Clothing clothing = repository.findByBrandAndExternalId(store.name(), externalId)
                .orElseGet(() -> new Clothing(store.name(), externalId));

        clothing.update(
                category.get(),
                product.title(),
                new BigDecimal(product.variants().getFirst().price()),
                store.currency(),
                product.images().getFirst().src(),
                store.url() + "/products/" + product.handle());
        repository.save(clothing);
        return true;
    }
}
