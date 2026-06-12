create table open_radar_feed_item_ai_result (
    id bigint primary key auto_increment,
    user_id bigint null,
    item_id bigint not null comment 'RSS item ID',
    summary text null,
    model_name varchar(128) null,
    prompt_version varchar(32) null,
    status tinyint not null default 0 comment '0 pending, 1 success, 2 failed',
    error_msg varchar(1024) null,
    processed_at datetime null,
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp on update current_timestamp,
    deleted tinyint not null default 0,
    unique key uk_item_ai_result_deleted (item_id, deleted),
    key idx_user_status (user_id, status),
    key idx_processed_at (processed_at),
    constraint fk_ai_result_item foreign key (item_id) references open_radar_feed_item(id)
) engine=InnoDB default charset=utf8mb4;
