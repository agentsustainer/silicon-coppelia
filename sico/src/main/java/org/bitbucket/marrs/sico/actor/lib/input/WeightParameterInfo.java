package org.bitbucket.marrs.sico.actor.lib.input;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

public class WeightParameterInfo {
    private double similarityWeight;
    private double dissimilarityWeight;
    private double satisfactionWeight;
    private double idtWeight;
//    private decisionWeightMatrix;
//    private decisionRowMapping;
//    private engagementWeightMatrix;
//    private engagementRowMapping;
//    private useIntentionsWeightMatrix;
//    private useIntentionsRowMapping;
    
	public WeightParameterInfo(String name,
			Double affNeg) {
	}

	public void validate() {
	}

	private void validate(Double weightValue) {
		checkNotNull(weightValue);
		checkState(weightValue >= 0.0 && weightValue <= 1.0, "Illegal weight value: " + weightValue);
	}

}
