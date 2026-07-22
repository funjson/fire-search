package com.funjson.firesearch.policy;

public interface PolicyResolver {
    EffectivePolicy resolve(AccessScope scope, String policyReference);
}
