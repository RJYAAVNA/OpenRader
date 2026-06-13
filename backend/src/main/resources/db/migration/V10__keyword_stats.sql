create table open_radar_keyword_stat (
    id bigserial primary key,
    keyword varchar(100) not null,
    keyword_type varchar(30) not null,
    stat_date date not null,
    period_type varchar(30) not null,
    article_count integer not null default 0,
    source_count integer not null default 0,
    growth_rate decimal(10,4),
    heat_score decimal(10,4),
    created_at timestamptz not null default now(),
    constraint uk_keyword_stat unique (keyword, keyword_type, stat_date, period_type)
);
create index idx_keyword_stat_date on open_radar_keyword_stat(stat_date);
create index idx_keyword_stat_score on open_radar_keyword_stat(heat_score desc);
