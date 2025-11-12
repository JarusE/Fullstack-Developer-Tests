package com.example.test.jobs;

import com.example.test.domain.model.Product;
import com.example.test.domain.repo.ProductRepo;
import com.example.test.domain.repo.VariantRepo;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Scheduled job that periodically fetches products from a public JSON endpoint
 * and upserts them into the local database along with their variants.
 *
 * Implementation notes:
 * - Uses Spring's RestClient for simple HTTP GET.
 * - Limits ingestion to 50 items per run to keep the demo lightweight.
 * - Inserts product if external id not present; otherwise reuses existing id.
 * - Inserts variants idempotently using ON CONFLICT DO NOTHING.
 */
@Component
public class ProductIngestJob {
    private final ProductRepo products;
    private final VariantRepo variants;
    private final RestClient http = RestClient.create();

    public ProductIngestJob(ProductRepo products, VariantRepo variants) {
        this.products = products;
        this.variants = variants;
    }

    /**
     * Triggers ingestion immediately at startup and then every hour thereafter.
     */
    @Scheduled(initialDelay = 0, fixedDelayString = "PT1H")
    public void fetchAndStore() {
        System.out.println("Fetching and storing products");

        Map<String, Object> response = http.get()
                .uri("https://famme.no/products.json")
                .retrieve()
                .body(Map.class);
        if (response == null || !response.containsKey("products")) {
            System.err.println("No products found");
            return;
        }

        List<Map<String, Object>> list = (List<Map<String, Object>>) response.get("products");

        if (list == null || list.isEmpty()) {
            System.out.println("No products found");
            return;
        }

        list.stream().limit(50).forEach(item -> {
            String ext = String.valueOf(item.get("id"));
            String title = (String) item.getOrDefault("title", "No title");
            String handle = (String) item.getOrDefault("handle", "");
            String vendor = (String) item.getOrDefault("vendor", "");

            Long productId = products.findByExternalId(ext)
                    .map(Product::id)
                    .orElseGet(() -> products.insert(new Product(null, ext, title, handle, vendor)));

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> vars = (List<Map<String, Object>>) item.get("variants");
            if (vars != null) {
                vars.forEach(v -> {
                    String vExt = String.valueOf(v.get("id"));
                    String vTitle = (String) v.getOrDefault("title", "Untitled");
                    BigDecimal price = new BigDecimal(String.valueOf(v.getOrDefault("price", 0)));
                    String sku = (String) v.getOrDefault("sku", "");

                    variants.insert(productId, vExt, vTitle, price, sku);
                });
            }
        });
        System.out.println("Done");
    }
}
