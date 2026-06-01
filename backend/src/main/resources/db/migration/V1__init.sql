create table source (
    id bigserial primary key,
    name varchar(160) not null,
    url varchar(1024) not null unique,
    category varchar(80) not null,
    enabled boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table content (
    id bigserial primary key,
    source_id bigint not null references source(id) on delete cascade,
    title varchar(512) not null,
    url varchar(1024) not null unique,
    author varchar(160),
    publish_time timestamptz,
    content text,
    summary text,
    keywords text,
    category varchar(64) not null default 'OTHER',
    opportunity_type varchar(64),
    opportunity_reason text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index idx_content_publish_time on content(publish_time desc);
create index idx_content_created_at on content(created_at desc);
create index idx_content_category on content(category);

create table user_behavior (
    id bigserial primary key,
    content_id bigint references content(id) on delete cascade,
    action varchar(64) not null,
    weight integer not null default 1,
    created_at timestamptz not null default now()
);

create table opportunity (
    id bigserial primary key,
    title varchar(240) not null,
    reason text not null,
    category varchar(64) not null,
    confidence integer not null,
    source_count integer not null,
    created_at timestamptz not null default now()
);

create index idx_opportunity_created_at on opportunity(created_at desc);
