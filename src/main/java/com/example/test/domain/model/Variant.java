package com.example.test.domain.model;

import java.math.BigDecimal;

/**
 * Immutable product variant DTO mapped from the database.
 * Variants belong to a {@link com.example.test.domain.model.Product} and capture
 * properties such as price and SKU.
 *
 * @param id         internal database identifier (primary key)
 * @param productId  owning product id (foreign key)
 * @param externalId optional id from the source system
 * @param title      human readable variant title
 * @param price      price as BigDecimal to preserve precision
 * @param sku        stock keeping unit
 */
public record Variant(Long id, Long productId, String externalId, String title, BigDecimal price, String sku) {

}
