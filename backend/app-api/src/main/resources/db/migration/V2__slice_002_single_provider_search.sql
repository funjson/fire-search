create table provider_profile_version (
    provider_key varchar(100) not null,
    version_no varchar(40) not null,
    provider_type varchar(40) not null,
    capabilities_json varchar(8000) not null,
    status varchar(32) not null,
    primary key (provider_key, version_no)
);

create table derived_query (
    id uuid primary key,
    run_id uuid not null references retrieval_run(id),
    text_ciphertext varchar(8000) null,
    text_fingerprint varchar(64) not null,
    rewrite_type varchar(40) not null,
    purpose varchar(100) not null,
    target_provider varchar(100) not null,
    round_no integer not null,
    ordinal_no integer not null,
    unique (run_id, round_no, ordinal_no)
);

create table provider_invocation (
    id uuid primary key,
    run_id uuid not null references retrieval_run(id),
    derived_query_id uuid null references derived_query(id),
    provider_key varchar(100) not null,
    provider_version varchar(40) not null,
    attempt_no integer not null,
    operation varchar(40) not null,
    status varchar(32) not null,
    started_at timestamp with time zone not null,
    ended_at timestamp with time zone not null,
    result_count integer not null,
    error_code varchar(100) null
);
create index idx_provider_invocation_run on provider_invocation(run_id, started_at);

create table search_hit (
    id uuid primary key,
    run_id uuid not null references retrieval_run(id),
    canonical_url varchar(4000) not null,
    title varchar(1000) not null,
    snippet varchar(8000) null,
    published_at timestamp with time zone null,
    language varchar(20) null,
    fusion_rank integer not null,
    ranking_reasons varchar(2000) not null,
    unique (run_id, canonical_url)
);
create index idx_search_hit_run_rank on search_hit(run_id, fusion_rank);

create table search_hit_source (
    hit_id uuid not null references search_hit(id),
    invocation_id uuid not null references provider_invocation(id),
    provider_key varchar(100) not null,
    provider_version varchar(40) not null,
    provider_rank integer not null,
    provider_score_raw double precision null,
    primary key (hit_id, invocation_id, provider_rank)
);

insert into provider_profile_version(provider_key, version_no, provider_type, capabilities_json, status)
values ('fake-search', 'v1', 'SEARCH',
        '{"languages":["zh","en"],"freshness":false,"domain_filter":false,"max_results":10}', 'ACTIVE');
