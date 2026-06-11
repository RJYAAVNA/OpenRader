create table open_radar_feed_source (
    id bigserial primary key,
    user_id bigint,
    name varchar(128) not null,
    url varchar(1024) not null,
    site_url varchar(1024),
    description varchar(512),
    category varchar(64),
    status smallint not null default 1,
    fetch_interval_minutes integer,
    last_fetch_at timestamptz,
    last_success_at timestamptz,
    last_error_msg varchar(1024),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    deleted smallint not null default 0,
    constraint uk_feed_source_user_url_deleted unique (user_id, url, deleted)
);

create index idx_feed_source_user_status on open_radar_feed_source(user_id, status);
create index idx_feed_source_last_fetch_at on open_radar_feed_source(last_fetch_at);

create table open_radar_feed_item (
    id bigserial primary key,
    user_id bigint,
    source_id bigint not null references open_radar_feed_source(id),
    guid varchar(512),
    title varchar(512) not null,
    link varchar(1024),
    author varchar(128),
    summary text,
    content text,
    published_at timestamptz,
    fetched_at timestamptz not null,
    raw_hash varchar(64),
    read_status smallint not null default 0,
    favorite_status smallint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    deleted smallint not null default 0
);

create index idx_feed_item_source_published on open_radar_feed_item(source_id, published_at desc);
create index idx_feed_item_user_published on open_radar_feed_item(user_id, published_at desc);
create index idx_feed_item_user_read on open_radar_feed_item(user_id, read_status);
create index idx_feed_item_user_favorite on open_radar_feed_item(user_id, favorite_status);
create index idx_feed_item_source_hash on open_radar_feed_item(source_id, raw_hash);
