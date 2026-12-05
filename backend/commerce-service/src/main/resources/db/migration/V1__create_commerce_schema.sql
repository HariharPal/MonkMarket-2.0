CREATE SCHEMA IF NOT EXISTS commerce;

CREATE TABLE commerce.brands (
    brand_id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(160) NOT NULL,
    description TEXT,
    website_url VARCHAR(500),
    logo_storage_key VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_brands_slug UNIQUE (slug)
);

CREATE TABLE commerce.categories (
    category_id UUID PRIMARY KEY,
    parent_id UUID,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    slug VARCHAR(160) NOT NULL,
    image_storage_key VARCHAR(500),
    display_order INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_categories_slug UNIQUE (slug),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id)
        REFERENCES commerce.categories(category_id)
);
CREATE INDEX idx_categories_parent_id ON commerce.categories(parent_id);

CREATE TABLE commerce.brand_requests (
    request_id UUID PRIMARY KEY,
    seller_id UUID NOT NULL,
    brand_name VARCHAR(120) NOT NULL,
    website_url VARCHAR(500),
    description TEXT,
    request_reason TEXT NOT NULL,
    request_status VARCHAR(20) NOT NULL,
    approved_brand_id UUID,
    reviewed_by UUID,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_brand_requests_approved_brand FOREIGN KEY (approved_brand_id)
        REFERENCES commerce.brands(brand_id)
);
CREATE INDEX idx_brand_requests_status_created ON commerce.brand_requests(request_status, created_at);
CREATE INDEX idx_brand_requests_seller ON commerce.brand_requests(seller_id);

CREATE TABLE commerce.category_requests (
    request_id UUID PRIMARY KEY,
    seller_id UUID NOT NULL,
    parent_category_id UUID,
    category_name VARCHAR(200) NOT NULL,
    suggested_slug VARCHAR(160),
    description TEXT,
    request_reason TEXT NOT NULL,
    request_status VARCHAR(20) NOT NULL,
    approved_category_id UUID,
    reviewed_by UUID,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_category_requests_parent FOREIGN KEY (parent_category_id)
        REFERENCES commerce.categories(category_id),
    CONSTRAINT fk_category_requests_approved_category FOREIGN KEY (approved_category_id)
        REFERENCES commerce.categories(category_id)
);
CREATE INDEX idx_category_requests_status_created ON commerce.category_requests(request_status, created_at);
CREATE INDEX idx_category_requests_seller ON commerce.category_requests(seller_id);

CREATE TABLE commerce.category_attribute_definitions (
    attribute_id UUID PRIMARY KEY,
    category_id UUID NOT NULL,
    attribute_code VARCHAR(80) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    data_type VARCHAR(30) NOT NULL,
    scope VARCHAR(20) NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    is_filterable BOOLEAN NOT NULL DEFAULT FALSE,
    is_searchable BOOLEAN NOT NULL DEFAULT FALSE,
    unit VARCHAR(30),
    allowed_values JSONB NOT NULL DEFAULT '[]'::jsonb,
    aliases JSONB NOT NULL DEFAULT '[]'::jsonb,
    validation_rules JSONB NOT NULL DEFAULT '{}'::jsonb,
    display_order INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_category_attribute_code UNIQUE (category_id, attribute_code),
    CONSTRAINT fk_category_attribute_category FOREIGN KEY (category_id)
        REFERENCES commerce.categories(category_id),
    CONSTRAINT ck_category_attribute_allowed_values_array CHECK (jsonb_typeof(allowed_values) = 'array'),
    CONSTRAINT ck_category_attribute_aliases_array CHECK (jsonb_typeof(aliases) = 'array'),
    CONSTRAINT ck_category_attribute_validation_object CHECK (jsonb_typeof(validation_rules) = 'object')
);
CREATE INDEX idx_category_attribute_category ON commerce.category_attribute_definitions(category_id);

CREATE TABLE commerce.products (
    product_id UUID PRIMARY KEY,
    category_id UUID NOT NULL,
    brand_id UUID,
    name VARCHAR(180) NOT NULL,
    short_description VARCHAR(500),
    description TEXT,
    slug VARCHAR(220) NOT NULL,
    attributes JSONB NOT NULL DEFAULT '{}'::jsonb,
    product_status VARCHAR(30) NOT NULL,
    created_by_actor_id UUID,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_products_slug UNIQUE (slug),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id)
        REFERENCES commerce.categories(category_id),
    CONSTRAINT fk_products_brand FOREIGN KEY (brand_id)
        REFERENCES commerce.brands(brand_id),
    CONSTRAINT ck_products_attributes_object CHECK (jsonb_typeof(attributes) = 'object')
);
CREATE INDEX idx_products_category_status ON commerce.products(category_id, product_status);
CREATE INDEX idx_products_brand_id ON commerce.products(brand_id);
CREATE INDEX idx_products_status_created ON commerce.products(product_status, created_at);

CREATE TABLE commerce.product_variants (
    variant_id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    option_key VARCHAR(500) NOT NULL,
    option_values JSONB NOT NULL DEFAULT '{}'::jsonb,
    gtin VARCHAR(14),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_product_variant_option_key UNIQUE (product_id, option_key),
    CONSTRAINT uk_product_variants_product_variant UNIQUE (product_id, variant_id),
    CONSTRAINT fk_product_variants_product FOREIGN KEY (product_id)
        REFERENCES commerce.products(product_id),
    CONSTRAINT uk_product_variants_gtin UNIQUE (gtin),
    CONSTRAINT ck_product_variants_option_values_object CHECK (jsonb_typeof(option_values) = 'object'),
    CONSTRAINT ck_product_variants_gtin_length CHECK (gtin IS NULL OR length(gtin) BETWEEN 8 AND 14)
);
CREATE INDEX idx_product_variants_product_id ON commerce.product_variants(product_id);

CREATE TABLE commerce.seller_listings (
    listing_id UUID PRIMARY KEY,
    seller_id UUID NOT NULL,
    product_id UUID NOT NULL,
    supplemental_attributes JSONB NOT NULL DEFAULT '{}'::jsonb,
    listing_status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_seller_listing_product UNIQUE (seller_id, product_id),
    CONSTRAINT uk_seller_listing_id_seller UNIQUE (listing_id, seller_id),
    CONSTRAINT fk_seller_listings_product FOREIGN KEY (product_id)
        REFERENCES commerce.products(product_id),
    CONSTRAINT ck_seller_listings_supplemental_attributes_object
        CHECK (jsonb_typeof(supplemental_attributes) = 'object')
);
CREATE INDEX idx_seller_listings_product_status ON commerce.seller_listings(product_id, listing_status);

CREATE TABLE commerce.seller_offers (
    offer_id UUID PRIMARY KEY,
    listing_id UUID NOT NULL,
    seller_id UUID NOT NULL,
    variant_id UUID NOT NULL,
    seller_sku VARCHAR(100) NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    compare_at_price NUMERIC(12,2),
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    offer_status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_seller_offer_listing_variant UNIQUE (listing_id, variant_id),
    CONSTRAINT fk_seller_offers_listing_seller FOREIGN KEY (listing_id, seller_id)
        REFERENCES commerce.seller_listings(listing_id, seller_id),
    CONSTRAINT fk_seller_offers_variant FOREIGN KEY (variant_id)
        REFERENCES commerce.product_variants(variant_id),
    CONSTRAINT ck_seller_offers_price_positive CHECK (price > 0),
    CONSTRAINT ck_seller_offers_compare_price CHECK (compare_at_price IS NULL OR compare_at_price > price)
);
CREATE INDEX idx_seller_offers_seller_status ON commerce.seller_offers(seller_id, offer_status);
CREATE INDEX idx_seller_offers_variant_status ON commerce.seller_offers(variant_id, offer_status);
CREATE UNIQUE INDEX uk_seller_offer_seller_sku_ci
    ON commerce.seller_offers(seller_id, lower(seller_sku));

CREATE TABLE commerce.offer_inventory (
    offer_id UUID PRIMARY KEY,
    on_hand_quantity INTEGER NOT NULL DEFAULT 0,
    reserved_quantity INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_offer_inventory_offer FOREIGN KEY (offer_id)
        REFERENCES commerce.seller_offers(offer_id),
    CONSTRAINT ck_offer_inventory_nonnegative CHECK (on_hand_quantity >= 0 AND reserved_quantity >= 0),
    CONSTRAINT ck_offer_inventory_reserved_lte_on_hand CHECK (reserved_quantity <= on_hand_quantity)
);

CREATE TABLE commerce.inventory_movements (
    movement_id UUID PRIMARY KEY,
    offer_id UUID NOT NULL,
    movement_type VARCHAR(30) NOT NULL,
    on_hand_delta INTEGER NOT NULL,
    reserved_delta INTEGER NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    reference_type VARCHAR(40),
    reference_id UUID,
    actor_id UUID,
    note VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_inventory_movement_offer_idempotency UNIQUE (offer_id, idempotency_key),
    CONSTRAINT fk_inventory_movements_offer FOREIGN KEY (offer_id)
        REFERENCES commerce.seller_offers(offer_id)
);
CREATE INDEX idx_inventory_movements_offer_created ON commerce.inventory_movements(offer_id, created_at);
CREATE INDEX idx_inventory_movements_reference ON commerce.inventory_movements(reference_type, reference_id);

CREATE TABLE commerce.product_moderation_history (
    moderation_id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    actor_id UUID NOT NULL,
    action VARCHAR(30) NOT NULL,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    reason TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_product_moderation_product FOREIGN KEY (product_id)
        REFERENCES commerce.products(product_id)
);
CREATE INDEX idx_product_moderation_product_created
    ON commerce.product_moderation_history(product_id, created_at);

CREATE TABLE commerce.listing_moderation_history (
    moderation_id UUID PRIMARY KEY,
    listing_id UUID NOT NULL,
    actor_id UUID NOT NULL,
    action VARCHAR(30) NOT NULL,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    reason TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_listing_moderation_listing FOREIGN KEY (listing_id)
        REFERENCES commerce.seller_listings(listing_id)
);
CREATE INDEX idx_listing_moderation_listing_created
    ON commerce.listing_moderation_history(listing_id, created_at);

CREATE TABLE commerce.product_media_uploads (
    upload_id UUID PRIMARY KEY,
    seller_id UUID NOT NULL,
    temporary_storage_key VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    expected_size_bytes BIGINT NOT NULL,
    media_type VARCHAR(20) NOT NULL,
    upload_status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    confirmed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_product_media_upload_temp_key UNIQUE (temporary_storage_key),
    CONSTRAINT ck_product_media_upload_size CHECK (expected_size_bytes > 0)
);
CREATE INDEX idx_product_media_upload_seller_status
    ON commerce.product_media_uploads(seller_id, upload_status);
CREATE INDEX idx_product_media_upload_expiry ON commerce.product_media_uploads(expires_at);

CREATE TABLE commerce.product_media (
    media_id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    variant_id UUID,
    upload_id UUID,
    storage_key VARCHAR(500) NOT NULL,
    media_type VARCHAR(20) NOT NULL,
    alt_text VARCHAR(300),
    display_order INTEGER NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_product_media_storage_key UNIQUE (storage_key),
    CONSTRAINT uk_product_media_upload UNIQUE (upload_id),
    CONSTRAINT fk_product_media_product FOREIGN KEY (product_id)
        REFERENCES commerce.products(product_id),
    CONSTRAINT fk_product_media_variant FOREIGN KEY (variant_id)
        REFERENCES commerce.product_variants(variant_id),
    CONSTRAINT fk_product_media_variant_product FOREIGN KEY (product_id, variant_id)
        REFERENCES commerce.product_variants(product_id, variant_id),
    CONSTRAINT fk_product_media_upload FOREIGN KEY (upload_id)
        REFERENCES commerce.product_media_uploads(upload_id)
);
CREATE INDEX idx_product_media_product_order ON commerce.product_media(product_id, display_order);
CREATE UNIQUE INDEX uk_product_media_primary_per_product
    ON commerce.product_media(product_id) WHERE is_primary = TRUE AND variant_id IS NULL;
CREATE UNIQUE INDEX uk_product_media_primary_per_variant
    ON commerce.product_media(variant_id) WHERE is_primary = TRUE AND variant_id IS NOT NULL;

CREATE TABLE commerce.catalog_submissions (
    submission_id UUID PRIMARY KEY,
    seller_id UUID NOT NULL,
    target_product_id UUID,
    category_id UUID,
    brand_id UUID,
    submission_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    proposed_additional_attributes JSONB NOT NULL DEFAULT '[]'::jsonb,
    proposed_variant_offers JSONB NOT NULL DEFAULT '[]'::jsonb,
    media_upload_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
    attribute_decisions JSONB NOT NULL DEFAULT '[]'::jsonb,
    submission_status VARCHAR(30) NOT NULL,
    result_product_id UUID,
    result_listing_id UUID,
    reviewed_by UUID,
    reviewed_at TIMESTAMPTZ,
    review_notes TEXT,
    rejection_reason TEXT,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_catalog_submissions_target_product FOREIGN KEY (target_product_id)
        REFERENCES commerce.products(product_id),
    CONSTRAINT fk_catalog_submissions_category FOREIGN KEY (category_id)
        REFERENCES commerce.categories(category_id),
    CONSTRAINT fk_catalog_submissions_brand FOREIGN KEY (brand_id)
        REFERENCES commerce.brands(brand_id),
    CONSTRAINT fk_catalog_submissions_result_product FOREIGN KEY (result_product_id)
        REFERENCES commerce.products(product_id),
    CONSTRAINT fk_catalog_submissions_result_listing FOREIGN KEY (result_listing_id)
        REFERENCES commerce.seller_listings(listing_id),
    CONSTRAINT ck_catalog_submissions_target CHECK (target_product_id IS NOT NULL OR category_id IS NOT NULL),
    CONSTRAINT ck_catalog_submissions_payload_object CHECK (jsonb_typeof(submission_payload) = 'object'),
    CONSTRAINT ck_catalog_submissions_additional_attributes_array CHECK (jsonb_typeof(proposed_additional_attributes) = 'array'),
    CONSTRAINT ck_catalog_submissions_variant_offers_array CHECK (jsonb_typeof(proposed_variant_offers) = 'array'),
    CONSTRAINT ck_catalog_submissions_media_ids_array CHECK (jsonb_typeof(media_upload_ids) = 'array'),
    CONSTRAINT ck_catalog_submissions_attribute_decisions_array CHECK (jsonb_typeof(attribute_decisions) = 'array')
);
CREATE INDEX idx_catalog_submissions_seller_status
    ON commerce.catalog_submissions(seller_id, submission_status, created_at);
CREATE INDEX idx_catalog_submissions_status_created
    ON commerce.catalog_submissions(submission_status, created_at);
CREATE INDEX idx_catalog_submissions_target_product
    ON commerce.catalog_submissions(target_product_id);
