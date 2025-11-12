--
-- Flyway migration V1: Initialize schema for products and variants.
--
-- Tables
--   products: top-level product metadata imported from a remote source.
--   variants: per-product variants (size/color etc.) including price and SKU.
--
-- Conventions
--   - bigserial primary keys for internal ids
--   - external_id holds the source system id when available
--   - foreign key on variants.product_id referencing products(id) with cascade delete
--
-- Indexes
--   - GIN index on products.title using to_tsvector('simple', title) to accelerate search
--
create table if not exists products(
    id bigserial primary key,
    external_id text unique,
    title text not null,
    handle text,
    vendor text,
    created_at timestamptz default now()
);

create table if not exists variants(
    id bigserial primary key,
    product_id bigint not null references products(id) on delete cascade,
    external_id text,
    title text,
    price numeric(10,2),
    sku text,
    unique (product_id, external_id)
);

create index if not exists idx_products_title on products using gin (to_tsvector('simple', title));