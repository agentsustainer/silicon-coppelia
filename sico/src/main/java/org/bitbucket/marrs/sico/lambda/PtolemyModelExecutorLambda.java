package org.bitbucket.marrs.sico.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ptolemy.actor.CompositeActor;
import ptolemy.actor.Director;
import ptolemy.actor.Manager;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.domains.sdf.kernel.SDFDirector;
import ptolemy.kernel.util.Workspace;
import ptolemy.moml.MoMLParser;

import java.io.InputStream;
import java.util.Optional;

import static java.lang.String.format;

/**
 * Executor for Ptolemy II models in AWS Lambda.
 * Documentation: <a href="https://docs.aws.amazon.com/lambda/latest/dg/java-programming-model.html">Building Lambda Functions with Java</a>.
 */
public class PtolemyModelExecutorLambda implements RequestHandler<String,String> {
    private static final String MANAGER_PREFIX = "manager-";
    private static final String DIRECTOR_PREFIX = "director-";
    private static final String TEST_SUFFIX = "test";

    @Override
    public String handleRequest(String inputJson, Context context) {
        LambdaLogger logger = getLogger(context);
        String suffix = getSuffix(context);
        Workspace workspace = new Workspace();
        CompositeActor container = new TypedCompositeActor(workspace);
        try {
            Manager manager = new Manager(workspace, MANAGER_PREFIX + suffix);
            container.setManager(manager);

            Director director = new SDFDirector(container, DIRECTOR_PREFIX + suffix);
            logger.log(format("DEBUG: Director: %s", director));

            // TODO: select model based on inputJson
            InputStream momlStream = getClass().getResourceAsStream("/silicon-coppelia.xml");
            CompositeActor model = (CompositeActor) new MoMLParser(workspace).parse(null, "test model", momlStream);
            model.setManager(manager);

            // TODO: pass inputJson to actor

            manager.execute();
        } catch (Exception e) {
            logger.log(format("ERROR: %s", e));
            e.printStackTrace();
        }
        return "Success";
    }

    private LambdaLogger getLogger(Context context) {
        return Optional.ofNullable(context)
            .map(Context::getLogger)
            .orElseGet(() -> {
                Logger logger = LoggerFactory.getLogger(getClass());
                return new LambdaLogger() {

                    @Override
                    public void log(String message) {
                        logger.info("! {}", message);
                    }

                    @Override
                    public void log(byte[] message) {
                        log(format("! bytes: %s", message == null ? null : message.length));
                    }
                };
            });
    }

    private String getSuffix(Context context) {
        return Optional.ofNullable(context).map(Context::getAwsRequestId).orElse(TEST_SUFFIX);
    }
}
