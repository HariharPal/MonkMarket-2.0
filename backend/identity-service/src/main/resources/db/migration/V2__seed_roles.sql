INSERT INTO public.role (
    role_id,
    role_name,
    description,
    created_at
)
VALUES
    (gen_random_uuid(), 'CUSTOMER', 'Customer account', CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'SELLER', 'Seller account', CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'ADMIN',    'Administrator account', CURRENT_TIMESTAMP)
ON CONFLICT (role_name) DO NOTHING;