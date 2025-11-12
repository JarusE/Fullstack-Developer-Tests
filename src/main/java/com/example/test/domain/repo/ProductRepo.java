package com.example.test.domain.repo;

import com.example.test.domain.model.Product;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository encapsulating SQL access for {@link Product} entities using Spring's JdbcClient.
 *
 * All mapping is performed via Java records so column names in SELECT clauses must match
 * the record component names (id, external_id, title, handle, vendor) using underscored
 * database column names that Spring maps to record components.
 */
@Repository
public class ProductRepo {
    private final JdbcClient jdbc;
    public ProductRepo(JdbcClient jdbc) { this.jdbc = jdbc; }

    /**
     * Fetches the most recent products limited by the provided number.
     * @param limit maximum number of rows to return
     * @return products ordered by id descending
     */
    public List<Product> findAllLimited(int limit) {
        return jdbc.sql("""
                select id, external_id, title, handle, vendor
                from products
                order by id desc
                limit :lim
                """)
                .param("lim", limit)
                .query(Product.class)
                .list();
    }

    /**
     * Finds a product by its primary key.
     * @param id product id
     * @return Optional with product or empty if not found
     */
    public Optional<Product> findById(Long id) {
        return jdbc.sql("""
                select id, external_id, title, handle, vendor
                from products where id=:id
                """)
                .param("id", id)
                .query(Product.class)
                .optional();
    }

    /**
     * Finds a product by external id coming from the remote source.
     * @param externalId external identifier
     * @return Optional with product or empty if not present
     */
    public Optional<Product> findByExternalId(String externalId) {
        return jdbc.sql("""
                select id, external_id, title, handle, vendor
                from products where external_id=:ext
                """)
                .param("ext", externalId)
                .query(Product.class)
                .optional();
    }

    /**
     * Inserts a new product and returns the generated id.
     * @param p product to insert; id should be null
     * @return generated primary key
     */
    public Long insert(Product p) {
        return jdbc.sql("""
                insert into products (external_id, title, handle, vendor)
                values (:ext, :title, :handle, :vendor)
                returning id
                """)
                .param("ext", p.externalId())
                .param("title", p.title())
                .param("handle", p.handle())
                .param("vendor", p.vendor())
                .query(Long.class)
                .single();
    }

    /**
     * Updates mutable fields of a product.
     * @param id product id
     * @param title new title
     * @param handle new handle
     * @param vendor new vendor
     * @return number of rows affected (0 or 1)
     */
    public int update(Long id, String title, String handle, String vendor) {
        return jdbc.sql("""
                update products
                set title=:title, handle=:handle, vendor=:vendor
                where id=:id
                """)
                .param("id", id)
                .param("title", title)
                .param("handle", handle)
                .param("vendor", vendor)
                .update();
    }

    /**
     * Deletes a product by id. Variants referencing this product should be deleted first
     * to avoid foreign key errors unless ON DELETE CASCADE is configured for variants.
     * @param id product id
     * @return number of rows removed
     */
    public int deleteById(Long id) {
        return jdbc.sql("delete from products where id=:id")
                .param("id", id)
                .update();
    }

    /**
     * Performs a case-insensitive search on the product title using ILIKE and wildcards.
     * If query is blank, it returns all items up to the limit.
     * @param q search text
     * @param limit maximum number of rows
     * @return matching products ordered by id desc
     */
    public List<Product> searchByTitle(String q, int limit) {
        String query = (q == null || q.isBlank()) ? "%" : "%" + q + "%";
        return jdbc.sql("""
                select id, external_id, title, handle, vendor
                from products
                where title ilike :q
                order by id desc
                limit :lim
                """)
                .param("q", query)
                .param("lim", limit)
                .query(Product.class)
                .list();
    }
}
