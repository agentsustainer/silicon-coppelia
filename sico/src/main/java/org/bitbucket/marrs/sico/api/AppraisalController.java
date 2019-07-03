package org.bitbucket.marrs.sico.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(path = "api")
public class AppraisalController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @RequestMapping(path = "appraise", method = RequestMethod.GET)
    public void ping() {
        LOGGER.debug("ping");
    }

    @RequestMapping(path = "appraise", method = RequestMethod.POST, consumes = APPLICATION_JSON_VALUE)
    public Map<String,String> appraise(@RequestBody String appraisalInput) {
        LOGGER.debug("Appraisal input: {}", appraisalInput);
        Map<String,String> result = new HashMap<>();
        result.put("action_tendency", "APPROACH");
        return result;
    }
}
