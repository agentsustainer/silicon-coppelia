package org.bitbucket.marrs.sico.actor.lib.input;

import java.util.List;

public final class Input {
    private final List<FeatureInfo> features;
    private final BeliefInfo beliefs;
    private final WeightParameterInfo weightParameters;

    public Input(List<FeatureInfo> features, BeliefInfo beliefs, WeightParameterInfo weightParameters) {
        this.features = features;
        this.beliefs = beliefs;
        this.weightParameters = weightParameters;
    }

    public List<FeatureInfo> getFeatures() {
        return features;
    }

    public BeliefInfo getBeliefs() {
        return beliefs;
    }

    public WeightParameterInfo getWeightParameters() {
        return weightParameters;
    }
}
