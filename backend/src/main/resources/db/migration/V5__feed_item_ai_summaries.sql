create table open_radar_feed_item_ai_result (
    id bigserial primary key,
    user_id bigint,
    item_id bigint not null references open_radar_feed_item(id),
    summary text,
    model_name varchar(128),
    prompt_version varchar(32),
    status smallint not null default 0,
    error_msg varchar(1024),
    processed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    deleted smallint not null default 0,
    constraint uk_feed_item_ai_result_item_deleted unique (item_id, deleted)
);

create index idx_feed_item_ai_result_user_status on open_radar_feed_item_ai_result(user_id, status);
create index idx_feed_item_ai_result_processed_at on open_radar_feed_item_ai_result(processed_at);
