package org.bitbucket.marrs.sico.actor.lib.connect;

import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.createStringParameter;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.stringValue;

import java.net.URISyntaxException;
import java.nio.file.Paths;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.data.expr.ChoiceParameter;
import ptolemy.data.expr.Parameter;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public abstract class SwitchableDataSourceConnector extends TypedAtomicActor {

    private enum DataSourceFactory {
        FILE {
            @Override
            DataSource create(SwitchableDataSourceConnector connector) throws URISyntaxException {
//                URI baseUri = new URIBuilder(stringValue(connector.dataDirParameter)).build();
                String baseDir = stringValue(connector.dataDirParameter);

                return new FileAppraisalDataSource(Paths.get(baseDir, ACTIONS_LOOKUP_FILE).toUri(),
                    Paths.get(baseDir, ACTION_META_LOOKUP_FILE).toUri(),
                    Paths.get(baseDir, ACTION_GOALS_LOOKUP_FILE).toUri(),
                    Paths.get(baseDir, ACTION_GOALS_META_LOOKUP_FILE).toUri(),
                    Paths.get(baseDir, GOAL_META_LOOKUP_FILE).toUri(),
                    Paths.get(baseDir, SELF_LOOKUP_FILE).toUri());
            }
        }, SELEMCA {
            @Override
            DataSource create(SwitchableDataSourceConnector connector) throws URISyntaxException {
                return new EpistemicsAppraisalDataSource(stringValue(connector.queryUrlParameter));
            }
        };

        abstract DataSource create(SwitchableDataSourceConnector connector) throws Exception;
    }

    private static final String QUERY_URL = "queryUrl";

    private static final String DEFAULT_QUERY_URL = "http://localhost:8080/epistemics";

    private static final String DATA_DIR = "dataDirectory";
    private static final String DEFAULT_DATA_DIR = "data/";

    private static final String ACTIONS_LOOKUP_FILE = "actions.json";
    private static final String ACTION_META_LOOKUP_FILE = "action_meta.json";
    private static final String ACTION_GOALS_LOOKUP_FILE = "action_goals.json";
    private static final String ACTION_GOALS_META_LOOKUP_FILE = "action_goals_meta.json";
    private static final String GOAL_META_LOOKUP_FILE = "goal_meta.json";
    private static final String SELF_LOOKUP_FILE = "self.json";

    /**
     * Parameter for the URL of the epistemics engine. Defaults to
     * "http://localhost:8080/epistemics".
     */
    public Parameter queryUrlParameter;

    /**
     * Parameter for the path to the file containing data for the associations
     * of actions with features.
     */
    public Parameter dataDirParameter;

    private ChoiceParameter dataSourceParameter;
    private DataSource dataSource;

    public SwitchableDataSourceConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        this.dataSourceParameter = new ChoiceParameter(container, name, DataSourceFactory.class);

        this.queryUrlParameter = createStringParameter(this, QUERY_URL, DEFAULT_QUERY_URL);
        this.dataDirParameter = createStringParameter(this, DATA_DIR, DEFAULT_DATA_DIR);
    }

    @Override
    public void initialize() throws IllegalActionException {
        super.initialize();

        DataSourceFactory dataSourceFactory = (DataSourceFactory) dataSourceParameter.getChosenValue();
        try {
            dataSource = dataSourceFactory.create(this);
        } catch (Exception e) {
            throw new IllegalActionException(this, e, "Could not connect to data source.");
        }
    }

    protected DataSource getDataSource() {
        return dataSource;
    }
}
