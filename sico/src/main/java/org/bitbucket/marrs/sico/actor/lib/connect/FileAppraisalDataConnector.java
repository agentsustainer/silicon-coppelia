package org.bitbucket.marrs.sico.actor.lib.connect;

import static java.util.Collections.emptyList;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.createStringParameter;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.bitbucket.marrs.sico.actor.lib.compare.Relevance;
import org.bitbucket.marrs.sico.actor.lib.util.JsonFileLookup;
import org.bitbucket.marrs.sico.selemca.entity.Association;
import org.bitbucket.marrs.sico.selemca.entity.AssociationMeta;
import org.bitbucket.marrs.sico.selemca.entity.ConceptMeta;

import ptolemy.data.expr.Parameter;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

import com.google.common.reflect.TypeToken;

/**
 * FileAppraisalDataConnector provides data external data from files to the model.
 * <p>
 * The data in the files needs to be provided in JSON format. The data expected
 * includes:
 * <ul>
 *      <li>Actions associated with a feature</li>
 *      <li>The type of the actions</li>
 *      <li>Goals associated with actions</li>
 *      <li>Transition weights for the action - goal associations</li>
 *      <li>Ambitions weights for the goals</li>
 *      <li>Ambitions weights for the goals</li>
 *      <li>A weight matrix for the {@link Relevance} actor</li>
 *      <li>A row mapping associated with the weight matrix</li>
 * </ul>
 * Example files can be found in the <a href="file://data/">data folder</a>.
 */
public final class FileAppraisalDataConnector extends BaseAppraisalDataConnector {

    private static final Type CONCEPT_META_MAP_TYPE = new TypeToken<Map<String, List<ConceptMeta>>>() {/**/}.getType();
    private static final Type ASSOCIATION_MAP_TYPE = new TypeToken<Map<String, List<Association>>>() {/**/}.getType();
    private static final Type ASSOCIATION_META_MAP_TYPE = new TypeToken<Map<String, List<AssociationMeta>>>() {/**/}.getType();

    private static final String ASSOCIATRION_KEY_FORMAT = "[%s,%s]";

    private static final String ACTION_TYPE_RELATION = "action_type";
    private static final String GOAL_TYPE_RELATION = "goal_ambition";
    private static final String TRANSITION_WEIGTH_RELATION = "transition_weight";

    private static final String ACTIONS_LOOKUP_FILE = "actionsLookupFile";
    private static final String ACTION_META_LOOKUP_FILE = "actionMetaLookupFile";
    private static final String ACTION_GOALS_LOOKUP_FILE = "actionGoalsLookupFile";
    private static final String ACTION_GOALS_META_LOOKUP_FILE = "actionGoalsMetaLookupFile";
    private static final String GOAL_META_LOOKUP_FILE = "goalMetaLookupFile";
    private static final String SELF_LOOKUP_FILE = "selfLookupFile";

    private static final String ACTIONS_LOOKUP_PATH = "data/actions.json";
    private static final String ACTION_META_LOOKUP_PATH = "data/action_meta.json";
    private static final String ACTION_GOALS_LOOKUP_PATH = "data/action_goals.json";
    private static final String ACTION_GOALS_META_LOOKUP_PATH = "data/action_goals_meta.json";
    private static final String GOAL_META_LOOKUP_PATH = "data/goal_meta.json";
    private static final String SELF_LOOKUP_PATH = "data/self.json";

    private final JsonFileLookup<List<Association>, ?> actionsLookup;
    private final JsonFileLookup<List<ConceptMeta>, ?> actionMetaLookup;
    private final JsonFileLookup<List<Association>, ?> actionGoalsLookup;
    private final JsonFileLookup<List<AssociationMeta>, ?> actionGoalsMetaLookup;
    private final JsonFileLookup<List<ConceptMeta>, ?> goalMetaLookup;
    private final JsonFileLookup<List<ConceptMeta>, ?> selfLookup;

    /**
     * Parameter for the path to the file containing data for the associations
     * of actions with features.
     */
    public Parameter actionsFileNameParameter;

    /**
     * Parameter for the path to the file containing data for the types of
     * the actions.
     */
    public Parameter actionMetaFileNameParameter;

    /**
     * Parameter for the path to the file containing data for the associations
     * of goals with actions.
     */
    public Parameter actionGoalsFileNameParameter;

    /**
     * Parameter for the path to the file containing data for the transition
     * weights of the action - goal associations.
     */
    public Parameter actionGoalsMetaFileNameParameter;

    /**
     * Parameter for the path to the file containing data for the ambitions
     * of the goals.
     */
    public Parameter goalMetaFileNameParameter;

    /**
     * Parameter for the path to the file containing data for the weight matrix
     * and row mapping used by the {@link Relevance} actor.
     */
    public Parameter selfFileNameParameter;

    public FileAppraisalDataConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        this.actionsFileNameParameter = createStringParameter(this, ACTIONS_LOOKUP_FILE, ACTIONS_LOOKUP_PATH);
        this.actionsLookup = JsonFileLookup.create(actionsFileNameParameter, ASSOCIATION_MAP_TYPE);

        this.actionMetaFileNameParameter = createStringParameter(this, ACTION_META_LOOKUP_FILE, ACTION_META_LOOKUP_PATH);
        this.actionMetaLookup = JsonFileLookup.create(actionMetaFileNameParameter, CONCEPT_META_MAP_TYPE);

        this.actionGoalsFileNameParameter = createStringParameter(this, ACTION_GOALS_LOOKUP_FILE, ACTION_GOALS_LOOKUP_PATH);
        this.actionGoalsLookup = JsonFileLookup.create(actionGoalsFileNameParameter, ASSOCIATION_MAP_TYPE);

        this.actionGoalsMetaFileNameParameter = createStringParameter(this, ACTION_GOALS_META_LOOKUP_FILE, ACTION_GOALS_META_LOOKUP_PATH);
        this.actionGoalsMetaLookup = JsonFileLookup.create(actionGoalsMetaFileNameParameter, ASSOCIATION_META_MAP_TYPE);

        this.goalMetaFileNameParameter = createStringParameter(this, GOAL_META_LOOKUP_FILE, GOAL_META_LOOKUP_PATH);
        this.goalMetaLookup = JsonFileLookup.create(goalMetaFileNameParameter, CONCEPT_META_MAP_TYPE);

        this.selfFileNameParameter = createStringParameter(this, SELF_LOOKUP_FILE, SELF_LOOKUP_PATH);
        this.selfLookup = JsonFileLookup.create(selfFileNameParameter, CONCEPT_META_MAP_TYPE);
    }

    @Override
    protected List<Association> queryActions(String featureName) {
        return actionsLookup.get(featureName).orElse(emptyList());
    }

    @Override
    protected Optional<ConceptMeta> queryActionMeta(String actionName) throws IllegalActionException {
        Function<List<ConceptMeta>, Optional<ConceptMeta>> findAction = list -> list.stream()
                .filter(m -> m.getRelation().equalsIgnoreCase(ACTION_TYPE_RELATION))
                .findFirst();

        return actionMetaLookup.get(actionName)
                .map(findAction)
                .filter(Optional::isPresent)
                .map(Optional::get);
    }

    @Override
    protected List<Association> queryGoals(String actionName) {
        return actionGoalsLookup.get(actionName).orElse(emptyList());
    }

    @Override
    protected AssociationMeta queryActionGoalMeta(String actionName, String goalName) throws IllegalActionException {
        String key = String.format(ASSOCIATRION_KEY_FORMAT, actionName, goalName);

        return actionGoalsMetaLookup.get(key)
                .orElseThrow(() -> new IllegalActionException(this, "No metadata for " + actionName + ", " + goalName))
                .stream()
                .filter(m -> m.getRelation().equalsIgnoreCase(TRANSITION_WEIGTH_RELATION))
                .findFirst()
                .orElseThrow(() -> new IllegalActionException(this, "No metadata with relation " + TRANSITION_WEIGTH_RELATION + " for " + actionName + ", " + goalName));
    }

    @Override
    protected Optional<ConceptMeta> queryGoalMeta(String goalName) throws IllegalActionException {
        Function<List<ConceptMeta>, Optional<ConceptMeta>> findAction = list -> list.stream()
                .filter(m -> m.getRelation().equalsIgnoreCase(GOAL_TYPE_RELATION))
                .findFirst();

        return goalMetaLookup.get(goalName)
                .map(findAction)
                .filter(Optional::isPresent)
                .map(Optional::get);
    }

    @Override
    protected List<ConceptMeta> querySelf() throws IllegalActionException {
        return selfLookup.get("self")
                .orElseThrow(() -> new IllegalActionException(this, "No data for self found"));
    }
}
