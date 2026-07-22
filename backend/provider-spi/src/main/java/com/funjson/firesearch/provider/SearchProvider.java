package com.funjson.firesearch.provider;

public interface SearchProvider {
    ProviderProfile profile();
    ProviderSearchResult search(ProviderSearchCommand command);
}
