package org.bitbucket.marrs.sico.actor.lib.input;

import java.util.List;

final class Input {
    private final List<Feature> features;
    private final Beliefs beliefs;
    private final WeightParameters weightParameters;

    Input(List<Feature> features, Beliefs beliefs, WeightParameters weightParameters) {
        this.features = features;
        this.beliefs = beliefs;
        this.weightParameters = weightParameters;
    }

    List<Feature> getFeatures() {
        return features;
    }

    Beliefs getBeliefs() {
        return beliefs;
    }

    WeightParameters getWeightParameters() {
        return weightParameters;
    }
}
