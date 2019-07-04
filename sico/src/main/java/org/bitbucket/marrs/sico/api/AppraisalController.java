package org.bitbucket.marrs.sico.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ptolemy.actor.CompositeActor;
import ptolemy.actor.Director;
import ptolemy.actor.Manager;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.domains.sdf.kernel.SDFDirector;
import ptolemy.kernel.util.Workspace;
import ptolemy.moml.MoMLParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.invoke.MethodHandles;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

@RestController
@RequestMapping(path = "api")
public class AppraisalController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final String MANAGER_PREFIX = "manager-";
    private static final String DIRECTOR_PREFIX = "director-";
    private static final String TEST_SUFFIX = "test";

    @RequestMapping(path = "appraise", method = RequestMethod.GET)
    public void ping() {
        LOGGER.debug("ping");
    }

    @RequestMapping(path = "appraise/{context}", method = RequestMethod.POST, consumes = MULTIPART_FORM_DATA_VALUE)
    public Map<String,String> appraise(@PathVariable String context, @RequestPart MultipartFile file) {
        String suffix = StringUtils.isEmpty(context) ? TEST_SUFFIX : context;
        String input = readInput(file);

        LOGGER.debug("Appraisal input: {}: {}", suffix, input.replace("\n", "\\n"));
        Workspace workspace = new Workspace();
        CompositeActor container = new TypedCompositeActor(workspace);
        try {
            Manager manager = new Manager(workspace, MANAGER_PREFIX + suffix);
            container.setManager(manager);

            Director director = new SDFDirector(container, DIRECTOR_PREFIX + suffix);
            LOGGER.debug("Director: {}", director);

            // TODO: select model based on inputJson
            InputStream momlStream = getClass().getResourceAsStream("/silicon-coppelia.xml");
            CompositeActor model = (CompositeActor) new MoMLParser(workspace).parse(null, "test model", momlStream);
            model.setManager(manager);

            // TODO: pass inputJson to actor

            manager.execute();
        } catch (Exception e) {
            LOGGER.error("ERROR", e);
            e.printStackTrace();
        }
        return Collections.singletonMap("action_tendency", "APPROACH");
    }

    private String readInput(MultipartFile file) {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
                builder.append('\n');
            }
        } catch (IOException e) {
            LOGGER.warn("Exception while reading input", e);
        }
        return builder.toString();
    }
}
