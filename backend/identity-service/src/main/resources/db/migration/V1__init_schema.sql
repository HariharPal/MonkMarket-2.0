
CREATE TABLE users (
                       user_id           uuid PRIMARY KEY,
                       first_name        varchar(255),
                       last_name         varchar(255),
                       email             varchar(255) NOT NULL UNIQUE,
                       phone_number      varchar(255) UNIQUE,
                       date_of_birth     date,
                       gender            varchar(255) CHECK (gender IN ('MALE','FEMALE','OTHER')),
                       status            varchar(255) CHECK (status IN ('ACTIVE','INACTIVE','SUSPENDED','BANNED','PENDING')),
                       email_verified    boolean NOT NULL DEFAULT false,
                       profile_image_url varchar(255),
                       phone_verified    boolean NOT NULL DEFAULT false,
                       created_at        timestamp(6) NOT NULL,
                       updated_at        timestamp(6) NOT NULL,
                       last_login_at     timestamp(6)
);

CREATE TABLE role (
                      role_id     uuid PRIMARY KEY,
                      role_name   varchar(255) NOT NULL UNIQUE,
                      description varchar(255),
                      created_at  timestamp(6) NOT NULL
);

CREATE TABLE user_roles (
                            user_id     uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                            role_id     uuid NOT NULL REFERENCES role(role_id),
                            assigned_at timestamp(6) NOT NULL,
                            PRIMARY KEY (user_id, role_id)
);

CREATE TABLE auth_identifiers (
                                  identity_id      uuid PRIMARY KEY,
                                  user_id          uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                                  provider         varchar(255) NOT NULL CHECK (provider IN ('LOCAL','GOOGLE')),
                                  provider_user_id varchar(255),
                                  password_hash    varchar(255),
                                  created_at       timestamp(6) NOT NULL,
                                  updated_at       timestamp(6) NOT NULL,
                                  CONSTRAINT uq_auth_user_provider UNIQUE (user_id, provider)
);
CREATE UNIQUE INDEX uq_auth_provider_subject
    ON auth_identifiers (provider, provider_user_id) WHERE provider_user_id IS NOT NULL;

CREATE TABLE refresh_sessions (
                                  session_id             uuid PRIMARY KEY,
                                  user_id                uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                                  family_id              uuid NOT NULL,
                                  token_hash             varchar(64) NOT NULL UNIQUE,
                                  expires_at             timestamp(6) with time zone NOT NULL,
                                  revoked                boolean NOT NULL DEFAULT false,
                                  revoked_at             timestamp(6) with time zone,
                                  user_agent             varchar(255),
                                  ip_address             varchar(64),
                                  created_at             timestamp(6) with time zone NOT NULL,
                                  replaced_by_session_id uuid,
                                  last_used_at           timestamp(6) with time zone
);
CREATE INDEX idx_refresh_family ON refresh_sessions (family_id);
CREATE INDEX idx_refresh_user   ON refresh_sessions (user_id);

CREATE TABLE user_address (
                              address_id     uuid PRIMARY KEY,
                              user_id        uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                              address_type   varchar(255) CHECK (address_type IN ('HOME','WORK','OTHER')),
                              full_name      varchar(255),
                              phone          varchar(255) NOT NULL,
                              address_line_1 varchar(255),
                              address_line_2 varchar(255),
                              city           varchar(255),
                              state          varchar(255),
                              postal_code    varchar(255) NOT NULL,
                              country        varchar(255),
                              is_default     boolean NOT NULL DEFAULT false,
                              created_at     timestamp(6),
                              updated_at     timestamp(6)
);
CREATE INDEX idx_address_user ON user_address (user_id);
