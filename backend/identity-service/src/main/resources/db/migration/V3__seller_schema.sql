
CREATE TABLE seller_profiles (
                                 seller_id UUID PRIMARY KEY
                                     REFERENCES users(user_id) ON DELETE CASCADE,

                                 shop_name VARCHAR(150) NOT NULL,
                                 business_type VARCHAR(40),
                                 shop_description VARCHAR(700),
                                 gst_number VARCHAR(15),
                                 pan_number VARCHAR(10),

                                 seller_status VARCHAR(30) NOT NULL DEFAULT 'PENDING'
                                     CHECK (
                                         seller_status IN (
                                                           'PENDING',
                                                           'UNDER_REVIEW',
                                                           'APPROVED',
                                                           'REJECTED',
                                                           'SUSPENDED'
                                             )
                                         ),

                                 rejection_reason TEXT,
                                 reviewed_by UUID
                                     REFERENCES users(user_id) ON DELETE SET NULL,

                                 applied_at TIMESTAMP(6),
                                 reviewed_at TIMESTAMP(6),
                                 approved_at TIMESTAMP(6),

                                 shop_logo_storage_key VARCHAR(500),

                                 created_at TIMESTAMP(6),
                                 updated_at TIMESTAMP(6)
);

CREATE INDEX idx_seller_profiles_status_applied
    ON seller_profiles (seller_status, applied_at);


CREATE TABLE seller_pickup_addresses (
                                         address_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                         seller_id UUID NOT NULL
                                             REFERENCES seller_profiles(seller_id) ON DELETE CASCADE,

                                         full_name VARCHAR(125) NOT NULL,
                                         phone VARCHAR(20) NOT NULL,

                                         address_line1 VARCHAR(255) NOT NULL,
                                         address_line2 VARCHAR(255),

                                         city VARCHAR(100) NOT NULL,
                                         state VARCHAR(100) NOT NULL,
                                         pincode VARCHAR(10) NOT NULL,
                                         country VARCHAR(100) NOT NULL DEFAULT 'India',

                                         landmark VARCHAR(255),

                                         latitude DECIMAL(9, 6),
                                         longitude DECIMAL(9, 6),

                                         is_default BOOLEAN NOT NULL DEFAULT FALSE,

                                         created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                         updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

                                         CONSTRAINT chk_pickup_latitude
                                             CHECK (
                                                 latitude IS NULL
                                                     OR latitude BETWEEN -90 AND 90
                                                 ),

                                         CONSTRAINT chk_pickup_longitude
                                             CHECK (
                                                 longitude IS NULL
                                                     OR longitude BETWEEN -180 AND 180
                                                 )
);

CREATE INDEX idx_seller_pickup_addresses_seller_id
    ON seller_pickup_addresses (seller_id);

CREATE UNIQUE INDEX uq_seller_pickup_default_address
    ON seller_pickup_addresses (seller_id)
    WHERE is_default = TRUE;


CREATE TABLE seller_bank_accounts (
                                      account_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                      seller_id UUID NOT NULL
                                          REFERENCES seller_profiles(seller_id) ON DELETE CASCADE,

                                      account_holder_name VARCHAR(100) NOT NULL,
                                      account_number VARCHAR(255) NOT NULL,
                                      ifsc_code VARCHAR(11) NOT NULL,
                                      bank_name VARCHAR(100),

                                      is_verified BOOLEAN NOT NULL DEFAULT FALSE,
                                      verified_at TIMESTAMPTZ,

                                      created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                      updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

                                      CONSTRAINT uk_seller_bank_accounts_seller_id
                                          UNIQUE (seller_id),

                                      CONSTRAINT chk_seller_bank_verification
                                          CHECK (
                                              (
                                                  is_verified = FALSE
                                                      AND verified_at IS NULL
                                                  )
                                                  OR
                                              (
                                                  is_verified = TRUE
                                                      AND verified_at IS NOT NULL
                                                  )
                                              )
);


CREATE TABLE seller_documents (
                                  document_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                  seller_id UUID NOT NULL
                                      REFERENCES seller_profiles(seller_id) ON DELETE CASCADE,

                                  document_type VARCHAR(30) NOT NULL,

                                  storage_key VARCHAR(500) NOT NULL,

                                  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                                  rejection_reason TEXT,

                                  reviewed_by UUID
                                      REFERENCES users(user_id) ON DELETE SET NULL,

                                  reviewed_at TIMESTAMPTZ,

                                  uploaded_at TIMESTAMPTZ NOT NULL DEFAULT now(),

                                  CONSTRAINT chk_seller_document_type
                                      CHECK (
                                          document_type IN (
                                                            'PAN_CARD',
                                                            'GST_CERTIFICATE',
                                                            'AADHAAR',
                                                            'BUSINESS_REGISTRATION'
                                              )
                                          ),

                                  CONSTRAINT chk_seller_document_status
                                      CHECK (
                                          status IN (
                                                     'PENDING',
                                                     'VERIFIED',
                                                     'REJECTED'
                                              )
                                          ),

                                  CONSTRAINT chk_seller_document_review
                                      CHECK (
                                          (
                                              status = 'PENDING'
                                                  AND reviewed_at IS NULL
                                                  AND rejection_reason IS NULL
                                              )
                                              OR
                                          (
                                              status = 'VERIFIED'
                                                  AND reviewed_at IS NOT NULL
                                                  AND rejection_reason IS NULL
                                              )
                                              OR
                                          (
                                              status = 'REJECTED'
                                                  AND reviewed_at IS NOT NULL
                                                  AND rejection_reason IS NOT NULL
                                                  AND length(trim(rejection_reason)) > 0
                                              )
                                          )
);

CREATE INDEX idx_seller_documents_seller_id
    ON seller_documents (seller_id);

CREATE INDEX idx_seller_documents_status
    ON seller_documents (status);

CREATE INDEX idx_seller_documents_reviewed_by
    ON seller_documents (reviewed_by);