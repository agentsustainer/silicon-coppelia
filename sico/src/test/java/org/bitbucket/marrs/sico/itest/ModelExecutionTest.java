package org.bitbucket.marrs.sico.itest;

import java.io.InputStream;

import org.bitbucket.marrs.sico.actor.lib.test.ActorBaseTest;
import org.junit.Test;

import ptolemy.actor.CompositeActor;
import ptolemy.actor.Manager;
import ptolemy.actor.gui.ConfigurationApplication;
import ptolemy.kernel.util.Workspace;
import ptolemy.moml.MoMLParser;


public final class ModelExecutionTest extends ActorBaseTest {

    @Test
    public void modelExecutes() throws Exception {
        InputStream momlStream = getClass().getResourceAsStream("/silicon-coppelia.pub.xml");
        Workspace workspace = getWorkspace();
        CompositeActor model = (CompositeActor) new MoMLParser(workspace).parse(null, "test model", momlStream);
        Manager manager = getManager();
        model.setManager(manager);

        executeModel();
    }

//    @Test
//    public void modelMonitoredExecutes() throws Exception {
//        InputStream momlStream = getClass().dgetResourceAsStream("/silicon-coppelia-monitored.xml");
//        CompositeActor model = (CompositeActor) new MoMLParser(getWorkspace()).parse(null, "test model", momlStream);
//        model.setManager(getManager());
//
//        executeModel();
//    }
}
