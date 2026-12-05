
CREATE TABLE upload_tracking (
                                 upload_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                 owner_id UUID NOT NULL
                                     REFERENCES users(user_id) ON DELETE CASCADE,

                                 purpose VARCHAR(30) NOT NULL
                                     CHECK (
                                         purpose IN (
                                                     'KYC_DOCUMENT',
                                                     'AVATAR',
                                                     'SHOP_LOGO'
                                             )
                                         ),

                                 temporary_key VARCHAR(700) NOT NULL UNIQUE,

                                 declared_content_type VARCHAR(150) NOT NULL,

                                 declared_size_bytes BIGINT NOT NULL
                                     CHECK (declared_size_bytes > 0),

                                 status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                     CHECK (
                                         status IN (
                                                    'PENDING',
                                                    'CONFIRMED',
                                                    'EXPIRED'
                                             )
                                         ),

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT now(),

                                 expires_at TIMESTAMPTZ NOT NULL,

                                 confirmed_at TIMESTAMPTZ,

                                 final_key VARCHAR(700),

                                 CONSTRAINT chk_upload_tracking_temporary_key
                                     CHECK (length(trim(temporary_key)) > 0),

                                 CONSTRAINT chk_upload_tracking_expiry
                                     CHECK (expires_at > created_at),

                                 CONSTRAINT chk_upload_tracking_confirmation
                                     CHECK (
                                         (
                                             status = 'CONFIRMED'
                                                 AND confirmed_at IS NOT NULL
                                                 AND final_key IS NOT NULL
                                                 AND length(trim(final_key)) > 0
                                             )
                                             OR
                                         (
                                             status IN ('PENDING', 'EXPIRED')
                                                 AND confirmed_at IS NULL
                                                 AND final_key IS NULL
                                             )
                                         )
);

CREATE INDEX idx_upload_tracking_owner_status
    ON upload_tracking (owner_id, status);

CREATE INDEX idx_upload_tracking_status_expiry
    ON upload_tracking (status, expires_at);

CREATE INDEX idx_upload_tracking_owner_created
    ON upload_tracking (owner_id, created_at);