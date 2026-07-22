package com.funjson.firesearch.ranking;

public record SearchHitSource(String providerKey, String providerVersion,
                              int providerRank, Double providerScoreRaw) {
}
