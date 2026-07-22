create table tenant (
    id uuid primary key,
    name varchar(160) not null,
    status varchar(32) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table project (
    id uuid primary key,
    tenant_id uuid not null references tenant(id),
    name varchar(160) not null,
    environment varchar(32) not null,
    status varchar(32) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    unique (tenant_id, name, environment)
);

create table api_principal (
    id uuid primary key,
    project_id uuid not null references project(id),
    principal_type varchar(32) not null,
    display_name varchar(160) not null,
    role_set varchar(2000) not null,
    status varchar(32) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table retrieval_policy_version (
    id varchar(100) primary key,
    project_id uuid null references project(id),
    version_no integer not null,
    rules_json varchar(8000) not null,
    content_hash varchar(64) not null,
    status varchar(32) not null,
    valid_from timestamp with time zone not null,
    valid_to timestamp with time zone null
);

create table retrieval_run (
    id uuid primary key,
    tenant_id uuid not null,
    project_id uuid not null,
    principal_id uuid not null,
    operation varchar(40) not null,
    query_mode varchar(32) not null,
    status varchar(32) not null,
    policy_version_id varchar(100) not null,
    stop_reason varchar(100) null,
    idempotency_key varchar(200) null,
    request_hash varchar(64) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    version bigint not null,
    unique (project_id, operation, idempotency_key)
);
create index idx_retrieval_run_project_created on retrieval_run(project_id, created_at);
create index idx_retrieval_run_project_status on retrieval_run(project_id, status);

create table retrieval_request_snapshot (
    run_id uuid primary key references retrieval_run(id),
    query_ciphertext varchar(8000) null,
    query_fingerprint varchar(64) not null,
    query_mode varchar(32) not null,
    max_duration_ms bigint not null,
    max_provider_calls integer not null
);

create table budget_ledger (
    id uuid primary key,
    run_id uuid not null references retrieval_run(id),
    dimension varchar(40) not null,
    limit_value bigint not null,
    reserved_value bigint not null,
    consumed_value bigint not null,
    unit varchar(40) not null,
    unique (run_id, dimension)
);

create table run_event (
    id uuid primary key,
    run_id uuid not null references retrieval_run(id),
    event_type varchar(100) not null,
    occurred_at timestamp with time zone not null,
    payload_redacted varchar(8000) not null
);
create index idx_run_event_run_time on run_event(run_id, occurred_at);

create table outbox_event (
    id uuid primary key,
    aggregate_type varchar(100) not null,
    aggregate_id uuid not null,
    event_type varchar(100) not null,
    payload varchar(8000) not null,
    created_at timestamp with time zone not null,
    published_at timestamp with time zone null,
    attempts integer not null
);
create index idx_outbox_unpublished on outbox_event(published_at, created_at);

insert into tenant(id, name, status, created_at, updated_at)
values ('00000000-0000-0000-0000-000000000001', 'Development Tenant', 'ACTIVE', current_timestamp, current_timestamp);

insert into project(id, tenant_id, name, environment, status, created_at, updated_at)
values ('00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000001',
        'Development Project', 'dev', 'ACTIVE', current_timestamp, current_timestamp);

insert into api_principal(id, project_id, principal_type, display_name, role_set, status, created_at, updated_at)
values ('00000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002',
        'API_CLIENT', 'Development Client', '["retrieval:execute","run:read","run:cancel"]',
        'ACTIVE', current_timestamp, current_timestamp);

insert into retrieval_policy_version(id, project_id, version_no, rules_json, content_hash, status, valid_from)
values ('standard-v1', null, 1, '{"external_access_allowed":true,"max_duration_ms":10000,"max_provider_calls":10}',
        'standard-v1', 'ACTIVE', current_timestamp);

insert into retrieval_policy_version(id, project_id, version_no, rules_json, content_hash, status, valid_from)
values ('deny-external-v1', null, 1, '{"external_access_allowed":false}',
        'deny-external-v1', 'ACTIVE', current_timestamp);
