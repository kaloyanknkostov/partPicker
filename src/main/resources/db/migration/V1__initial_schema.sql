create table merchants (
    id bigserial primary key,
    source varchar(40) not null,
    name varchar(160) not null,
    website_url varchar(600),
    created_at timestamptz not null default now(),
    constraint uk_merchants_source_name unique (source, name)
);

create table products (
    id bigserial primary key,
    category varchar(40) not null,
    name varchar(300) not null,
    manufacturer varchar(120),
    model varchar(180),
    source varchar(40) not null,
    source_product_id varchar(180) not null,
    source_url varchar(800),
    image_url varchar(800),
    lowest_price_bgn_minor bigint,
    lowest_price_eur_minor bigint,
    rating numeric(4,2),
    shop_count integer,
    last_imported_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint uk_products_source_key unique (source, source_product_id)
);

create index ix_products_category_price on products (category, lowest_price_bgn_minor);
create index ix_products_name on products using gin (to_tsvector('simple', coalesce(name, '')));

create table product_specs (
    id bigserial primary key,
    product_id bigint not null references products(id) on delete cascade,
    spec_key varchar(120) not null,
    spec_value varchar(500) not null,
    constraint uk_product_specs_key unique (product_id, spec_key)
);

create table offers (
    id bigserial primary key,
    product_id bigint not null references products(id) on delete cascade,
    merchant_id bigint not null references merchants(id),
    title varchar(300),
    price_bgn_minor bigint,
    price_eur_minor bigint,
    availability varchar(160),
    delivery_info varchar(220),
    offer_url varchar(900),
    last_seen_at timestamptz not null default now()
);

create index ix_offers_product_price on offers (product_id, price_bgn_minor);

create table price_snapshots (
    id bigserial primary key,
    product_id bigint not null references products(id) on delete cascade,
    source varchar(40) not null,
    price_bgn_minor bigint,
    price_eur_minor bigint,
    captured_at timestamptz not null default now()
);

create table import_runs (
    id bigserial primary key,
    source varchar(40) not null,
    category varchar(40),
    status varchar(40) not null,
    requested_limit integer not null,
    processed_count integer not null default 0,
    created_count integer not null default 0,
    updated_count integer not null default 0,
    failed_count integer not null default 0,
    message text,
    started_at timestamptz not null default now(),
    finished_at timestamptz
);

create table pc_builds (
    id bigserial primary key,
    public_id varchar(64) not null unique,
    session_id varchar(120),
    name varchar(160) not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index ix_pc_builds_session on pc_builds (session_id);

create table build_items (
    id bigserial primary key,
    build_id bigint not null references pc_builds(id) on delete cascade,
    category varchar(40) not null,
    product_id bigint not null references products(id),
    created_at timestamptz not null default now(),
    constraint uk_build_items_single_category unique (build_id, category)
);
