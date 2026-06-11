alter table source add column group_name varchar(80) not null default '未分类';

create index idx_content_source_id on content(source_id);

create table opportunity_source (
    opportunity_id bigint not null references opportunity(id) on delete cascade,
    source_id bigint not null references source(id) on delete cascade,
    primary key (opportunity_id, source_id)
);

create index idx_opportunity_source_source_id on opportunity_source(source_id);
