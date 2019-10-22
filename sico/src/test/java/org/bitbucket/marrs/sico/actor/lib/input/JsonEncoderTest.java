package org.bitbucket.marrs.sico.actor.lib.input;

import static junit.framework.Assert.assertEquals;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.actor.lib.test.ActorBaseTest;
import org.bitbucket.marrs.sico.actor.lib.test.PortListener;
import org.junit.Test;

import ptolemy.data.RecordToken;
import ptolemy.data.StringToken;
import ptolemy.data.Token;
import ptolemy.kernel.util.KernelException;

public class JsonEncoderTest extends ActorBaseTest {

    @Test
    public void test() throws KernelException {
        JsonEncoder jsonInput = new JsonEncoder(getContainer(), "testSimilarity");

        // Don't use normal quotes as the string in StringToken is escaped
        feedConstantInput(jsonInput, jsonInput.rawInput, new StringToken("[{"
                + "  name: 'testFeature',"
                + "  positive: 0.0,"
                + "  negative: 1.0,"
                + "  aesthPos: 0.5,"
                + "  aesthNeg: 1.0,"
                + "  ethPos: 0.0,"
                + "  ethNeg: 0.5,"
                + "  epPos: 1.0,"
                + "  epNeg: 1.0,"
                + "  affPos: 0.0,"
                + "  affNeg: 0.0"
                + "}]"));

        PortListener<Token> outputFeatures = terminateOutput(jsonInput, jsonInput.featuresOutput);
//        PortListener<Token> outputAesthetics = terminateOutput(jsonInput, jsonInput.aestheticsOutput);
//        PortListener<Token> outputEthics = terminateOutput(jsonInput, jsonInput.ethicsOutput);
//        PortListener<Token> outputEpistemics = terminateOutput(jsonInput, jsonInput.epistemicsOutput);
//        PortListener<Token> outputAffordances = terminateOutput(jsonInput, jsonInput.affordancesOutput);

//        allowDisconnectedGraphs();
//        executeModel();
//
//        RecordToken featureRecord = (RecordToken) outputFeatures.getToken();
//        assertEquals(FUZZY_WEIGHT.convert(featureRecord.get("testFeature")).getPositiveWeight(), 0.0);
//        assertEquals(FUZZY_WEIGHT.convert(featureRecord.get("testFeature")).getNegativeWeight(), 1.0);
//
//        RecordToken aestheticsRecord = (RecordToken) outputAesthetics.getToken();
//        assertEquals(FUZZY_WEIGHT.convert(aestheticsRecord.get("testFeature")).getPositiveWeight(), 0.5);
//        assertEquals(FUZZY_WEIGHT.convert(aestheticsRecord.get("testFeature")).getNegativeWeight(), 1.0);
//
//        RecordToken ethicsRecord = (RecordToken) outputEthics.getToken();
//        assertEquals(FUZZY_WEIGHT.convert(ethicsRecord.get("testFeature")).getPositiveWeight(), 0.0);
//        assertEquals(FUZZY_WEIGHT.convert(ethicsRecord.get("testFeature")).getNegativeWeight(), 0.5);
//
//        RecordToken epistemicsRecord = (RecordToken) outputEpistemics.getToken();
//        assertEquals(FUZZY_WEIGHT.convert(epistemicsRecord.get("testFeature")).getPositiveWeight(), 1.0);
//        assertEquals(FUZZY_WEIGHT.convert(epistemicsRecord.get("testFeature")).getNegativeWeight(), 1.0);
//
//        RecordToken affordancesRecord = (RecordToken) outputAffordances.getToken();
//        assertEquals(FUZZY_WEIGHT.convert(affordancesRecord.get("testFeature")).getPositiveWeight(), 0.0);
//        assertEquals(FUZZY_WEIGHT.convert(affordancesRecord.get("testFeature")).getNegativeWeight(), 0.0);
    }
}
