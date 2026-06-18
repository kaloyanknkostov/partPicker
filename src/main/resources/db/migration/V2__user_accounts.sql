create table app_users (
    id bigserial primary key,
    email varchar(255) not null unique,
    password varchar(255) not null,
    display_name varchar(120),
    created_at timestamptz not null default now()
);

create unique index ix_app_users_email on app_users (lower(email));

-- Link builds to users (nullable, existing session-based builds keep working)
alter table pc_builds add column user_id bigint references app_users(id);
create index ix_pc_builds_user on pc_builds (user_id);

-- Allow naming builds
alter table pc_builds alter column name set default 'Нова конфигурация';
