package com.example.test.domain.repo;

import com.example.test.domain.model.Variant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository for CRUD-style access to {@link Variant} rows using JdbcClient.
 * Methods return simple DTO records to keep the data layer lightweight.
 */
@Repository
public class VariantRepo {
    private final JdbcClient jdbc;
    public VariantRepo(JdbcClient jdbc) { this.jdbc = jdbc; }

    /**
     * Finds all variants that belong to a given product.
     * @param productId owning product id
     * @return list of variants, possibly empty
     */
    public List<Variant> findByProductId(Long productId) {
        return jdbc.sql("""
                select id, product_id, external_id, title, price, sku
                from variants
                where product_id=:pid
                """)
                .param("pid", productId)
                .query(Variant.class)
                .list();
    }

    /**
     * Inserts a variant for the given product. If a variant with the same (product_id, external_id)
     * exists, the statement is ignored due to ON CONFLICT DO NOTHING.
     */
    public void insert(Long productId, String externalId, String title, BigDecimal price, String sku) {
        jdbc.sql("""
            insert into variants (product_id, external_id, title, price, sku)
            values (:pid, :ext, :title, :price, :sku)
            on conflict (product_id, external_id) do nothing
            """)
                .param("pid", productId)
                .param("ext", externalId)
                .param("title", title)
                .param("price", price)
                .param("sku", sku)
                .update();
    }

    /**
     * Deletes all variants belonging to the given product id.
     * @param productId owning product id
     * @return number of rows removed
     */
    public int deleteByProductId(Long productId) {
        return jdbc.sql("delete from variants where product_id=:pid")
                .param("pid", productId)
                .update();
    }
}
