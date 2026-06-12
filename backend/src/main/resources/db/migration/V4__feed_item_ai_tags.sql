create table open_radar_feed_item_tag (
    id bigserial primary key,
    user_id bigint,
    item_id bigint not null references open_radar_feed_item(id),
    source_id bigint not null references open_radar_feed_source(id),
    topic_tags jsonb,
    domain_tags jsonb,
    intent_tags jsonb,
    entities jsonb,
    importance_score smallint,
    quality_score smallint,
    tag_reason varchar(1024),
    model_name varchar(128),
    prompt_version varchar(32),
    tag_status smallint not null default 0,
    error_msg varchar(1024),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    deleted smallint not null default 0,
    constraint uk_feed_item_tag_item_deleted unique (item_id, deleted)
);

create index idx_feed_item_tag_user_status on open_radar_feed_item_tag(user_id, tag_status);
create index idx_feed_item_tag_source_status on open_radar_feed_item_tag(source_id, tag_status);
create index idx_feed_item_tag_importance on open_radar_feed_item_tag(importance_score);
create index idx_feed_item_tag_quality on open_radar_feed_item_tag(quality_score);
