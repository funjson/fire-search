insert into provider_profile_version(provider_key, version_no, provider_type, capabilities_json, status)
values ('fake-search-secondary', 'v1', 'SEARCH',
        '{"languages":["zh","en"],"freshness":true,"domain_filter":true,"max_results":10}', 'ACTIVE');
