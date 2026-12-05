ALTER TABLE seller_bank_accounts
    DROP CONSTRAINT IF EXISTS chk_seller_bank_verification;

ALTER TABLE seller_bank_accounts
    ADD COLUMN rejection_reason VARCHAR(255),
    ADD COLUMN reviewed_at TIMESTAMPTZ,
    ADD COLUMN reviewed_by UUID,
    ADD COLUMN verification_status VARCHAR(255);

UPDATE seller_bank_accounts
SET
    verification_status = CASE
                              WHEN is_verified = TRUE THEN 'VERIFIED'
                              ELSE 'PENDING'
        END,
    reviewed_at = CASE
                      WHEN is_verified = TRUE THEN verified_at
                      ELSE NULL
        END,
    rejection_reason = NULL;

ALTER TABLE seller_bank_accounts
    ALTER COLUMN verification_status SET DEFAULT 'PENDING',
    ALTER COLUMN verification_status SET NOT NULL;

ALTER TABLE seller_bank_accounts
    ADD CONSTRAINT fk_seller_bank_accounts_reviewed_by
        FOREIGN KEY (reviewed_by)
            REFERENCES users(user_id)
            ON DELETE SET NULL;

ALTER TABLE seller_bank_accounts
    ADD CONSTRAINT chk_seller_bank_verification
        CHECK (
            (
                verification_status = 'PENDING'
                    AND reviewed_at IS NULL
                    AND rejection_reason IS NULL
                )
                OR
            (
                verification_status = 'VERIFIED'
                    AND reviewed_at IS NOT NULL
                    AND rejection_reason IS NULL
                )
                OR
            (
                verification_status = 'REJECTED'
                    AND reviewed_at IS NOT NULL
                    AND rejection_reason IS NOT NULL
                    AND LENGTH(TRIM(rejection_reason)) > 0
                )
            );

ALTER TABLE seller_bank_accounts
    DROP COLUMN is_verified,
    DROP COLUMN verified_at;