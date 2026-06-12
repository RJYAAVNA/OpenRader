create table open_radar_user_article_behavior (
    id bigserial primary key,
    user_id bigint,
    item_id bigint not null references open_radar_feed_item(id),
    behavior_type varchar(30) not null,
    duration_seconds integer,
    created_at timestamptz not null default now()
);

create index idx_user_article_behavior_user on open_radar_user_article_behavior(user_id);
create index idx_user_article_behavior_item on open_radar_user_article_behavior(item_id);
create index idx_user_article_behavior_type_created on open_radar_user_article_behavior(behavior_type, created_at desc);

insert into open_radar_user_article_behavior (user_id, item_id, behavior_type, created_at)
select user_id, id, 'READ', coalesce(updated_at, created_at)
from open_radar_feed_item
where read_status = 1 and deleted = 0;
