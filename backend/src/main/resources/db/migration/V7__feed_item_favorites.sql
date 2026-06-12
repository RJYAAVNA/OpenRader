create table open_radar_feed_item_favorite (
    id bigserial primary key,
    user_id bigint,
    item_id bigint not null references open_radar_feed_item(id),
    created_at timestamptz not null default now(),
    constraint uk_feed_item_favorite_item unique (item_id)
);

create index idx_feed_item_favorite_user_created on open_radar_feed_item_favorite(user_id, created_at desc);

insert into open_radar_feed_item_favorite (user_id, item_id, created_at)
select user_id, id, coalesce(updated_at, created_at)
from open_radar_feed_item
where favorite_status = 1 and deleted = 0;
