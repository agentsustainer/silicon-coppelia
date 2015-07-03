package org.bitbucket.marrs.sico.actor.lib.compare;

import static junit.framework.Assert.assertEquals;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.actor.lib.test.ActorBaseTest;
import org.bitbucket.marrs.sico.actor.lib.test.PortListener;
import org.junit.Ignore;
import org.junit.Test;

import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.kernel.util.KernelException;

public class SimilarityTest extends ActorBaseTest {

    @Test
    @Ignore
    public void test() throws KernelException {
        Similarity similarity = new Similarity(getContainer(), "testSimilarity");

        similarity.getSelfSource().expression.setExpression("{ \"1111_feature\" = 1.0  }");

        similarity.getWeightsSource().expression.setExpression(
                "{ \"ethicsIndicative\" = 1.0, \"ethicsCounter\" = 1.0, "
                + "\"affordancesIndicative\" = 1.0, \"affordancesCounter\" = 1.0, "
                + "\"aestheticsIndicative\" = 1.0, \"aestheticsCounter\" = 1.0, "
                + "\"epistemicsIndicative\" = 1.0, \"epistemicsCounter\"=1.0 }");

        feedConstantInput(similarity, similarity.featuresInput, "{ \"1111_feature\" = 1.0 }");

        feedConstantInput(similarity, similarity.ethicsInput, "{ \"1111_feature\" = { \"indicative\" = 1.0, \"counter-indicative\" = 0.0 } }");
        feedConstantInput(similarity, similarity.affordancesInput, "{ \"1111_feature\" = { \"indicative\" = 1.0, \"counter-indicative\" = 0.0 } }");
        feedConstantInput(similarity, similarity.aestheticsInput, "{ \"1111_feature\" = { \"indicative\" = 1.0, \"counter-indicative\" = 0.0 } }");
        feedConstantInput(similarity, similarity.epistemicsInput, "{ \"1111_feature\" = { \"indicative\" = 1.0, \"counter-indicative\" = 0.0 } }");

        PortListener<Token> output = terminateOutput(similarity, similarity.similarityOutput);
        PortListener<Token> outputTotal = terminateOutput(similarity, similarity.similarityOutputTotal);

        allowDisconnectedGraphs();
        executeModel();

        RecordToken outputRecord = (RecordToken) output.getToken();
        assertEquals(1.0, FUZZY_WEIGHT.convert(outputRecord.get("1111_feature")).getPositiveWeight());
        assertEquals(0.0, FUZZY_WEIGHT.convert(outputRecord.get("1111_feature")).getNegativeWeight());

        RecordToken aggregateOutputRecord = (RecordToken) outputTotal.getToken();
        assertEquals(1.0, FUZZY_WEIGHT.convert(aggregateOutputRecord).getPositiveWeight());
        assertEquals(0.0, FUZZY_WEIGHT.convert(aggregateOutputRecord).getNegativeWeight());
    }
}
