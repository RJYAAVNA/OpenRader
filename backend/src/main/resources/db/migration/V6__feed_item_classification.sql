alter table open_radar_feed_item
    add column category varchar(64),
    add column category_confidence decimal(5,4);

create index idx_feed_item_category on open_radar_feed_item(category);
