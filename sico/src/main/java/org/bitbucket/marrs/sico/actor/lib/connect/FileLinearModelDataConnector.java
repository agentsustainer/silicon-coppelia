package org.bitbucket.marrs.sico.actor.lib.connect;

import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.createStringParameter;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import org.bitbucket.marrs.sico.actor.lib.util.JsonFileLookup;
import org.bitbucket.marrs.sico.selemca.entity.ConceptMeta;

import com.google.common.reflect.TypeToken;

import ptolemy.data.expr.Parameter;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public class FileLinearModelDataConnector extends LinearModelDataConnector {

    private static final Type CONCEPT_META_MAP_TYPE = new TypeToken<Map<String, List<ConceptMeta>>>() {/**/}.getType();

    private static final String SELF_LOOKUP_PATH = "data/self.json";
    private static final String SELF_LOOKUP_FILE = "selfLookupFile";

    private final JsonFileLookup<List<ConceptMeta>, ?> selfLookup;

    public Parameter selfFileNameParameter;

    public FileLinearModelDataConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        this.selfFileNameParameter = createStringParameter(this, SELF_LOOKUP_FILE, SELF_LOOKUP_PATH);
        this.selfLookup = JsonFileLookup.create(selfFileNameParameter, CONCEPT_META_MAP_TYPE);
    }

    @Override
    protected List<ConceptMeta> querySelf() throws IllegalActionException {
        return selfLookup.get("self")
                .orElseThrow(() -> new IllegalActionException(this, "No data for self found"));
    }
}
