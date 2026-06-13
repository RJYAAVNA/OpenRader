create table open_radar_opportunity_signal (
    id bigserial primary key,
    title varchar(500) not null,
    description text,
    domain varchar(100),
    evidence jsonb,
    suggestion text,
    score decimal(10,4),
    status varchar(30) not null default 'ACTIVE',
    generated_at timestamptz not null default now(),
    created_at timestamptz not null default now()
);
create index idx_opportunity_signal_score on open_radar_opportunity_signal(score desc);
create index idx_opportunity_signal_generated on open_radar_opportunity_signal(generated_at desc);
create table open_radar_opportunity_signal_source (
    signal_id bigint not null references open_radar_opportunity_signal(id) on delete cascade,
    source_id bigint not null references open_radar_feed_source(id),
    primary key(signal_id,source_id)
);
