-- Normalize existing tax identifiers.
UPDATE seller_profiles
SET
    pan_number = NULLIF(UPPER(TRIM(pan_number)), ''),
    gst_number = NULLIF(UPPER(TRIM(gst_number)), '');

-- One document of each type per seller.
CREATE UNIQUE INDEX uq_seller_documents_seller_type
    ON seller_documents (seller_id, document_type);

-- A PAN can belong to only one seller account.
CREATE UNIQUE INDEX uq_seller_profiles_pan_normalized
    ON seller_profiles (UPPER(TRIM(pan_number)))
    WHERE pan_number IS NOT NULL;