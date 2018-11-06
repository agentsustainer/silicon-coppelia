package org.bitbucket.marrs.sico.actor.lib.input;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static ptolemy.data.type.BaseType.STRING;

import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.TypedIORelation;
import ptolemy.actor.lib.io.FileReader;
import ptolemy.data.expr.StringParameter;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

/**
 * Reads encoded feature weights from JSON data in a file.
 */
public final class JsonFileEncoder extends TypedCompositeActor {
    public TypedIOPort featuresOutput;
    public TypedIOPort aestheticsOutput;
    public TypedIOPort ethicsOutput;
    public TypedIOPort epistemicsOutput;
    public TypedIOPort affordancesOutput;
    public TypedIOPort rawOutput;

    public TypedIORelation fileRelation;

    public FileReader fileReader;
    public JsonEncoder jsonEncoder;
    public StringParameter dataDir;

    public JsonFileEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);

        this.fileReader = new FileReader(this, "File input");
        this.fileRelation = new TypedIORelation(this, "File relation");
        this.fileReader.output.link(this.fileRelation);

        this.jsonEncoder = new JsonEncoder(this, "Json Encoder");

        this.featuresOutput = createRecordOutputPort(this, "Features");
        this.aestheticsOutput = createRecordOutputPort(this, "Aesthetics");
        this.ethicsOutput = createRecordOutputPort(this, "Ethics");
        this.epistemicsOutput = createRecordOutputPort(this, "Epistemics");
        this.affordancesOutput = createRecordOutputPort(this, "Affordances");
        this.rawOutput = createTypedOutputPort(this, "rawOutput", STRING);

        this.jsonEncoder.rawInput.link(this.fileRelation);

        connect(this.jsonEncoder.featuresOutput, this.featuresOutput);
        connect(this.jsonEncoder.aestheticsOutput, this.aestheticsOutput);
        connect(this.jsonEncoder.ethicsOutput, this.ethicsOutput);
        connect(this.jsonEncoder.epistemicsOutput, this.epistemicsOutput);
        connect(this.jsonEncoder.affordancesOutput, this.affordancesOutput);

        this.rawOutput.link(this.fileRelation);
    }
}
