package com.example.test.domain.model;

/**
 * Immutable product DTO mapped from the database using Spring's JdbcClient.
 *
 * @param id         internal database identifier (primary key)
 * @param externalId optional id from the remote source system
 * @param title      human readable product title (required)
 * @param handle     optional slug/handle
 * @param vendor     optional vendor/brand
 */
public record Product(Long id, String externalId, String title, String handle, String vendor) {
}
