create table open_radar_user_interest_profile (
    id bigserial primary key,
    user_id bigint not null default 0,
    interest_type varchar(30) not null,
    interest_name varchar(100) not null,
    score decimal(10,4) not null,
    behavior_count integer not null default 0,
    percentage decimal(10,4) not null,
    analyzed_at timestamptz not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint uk_interest_user_type_name unique (user_id, interest_type, interest_name)
);

create index idx_interest_user_score on open_radar_user_interest_profile(user_id, score desc);
