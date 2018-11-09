Silicon Coppélia
================

*Silicon Coppélia* is a software for modeling affective decision making.

In the following you can find instructions on several aspects of using the software.

## Invoking models and the *Ptolemy* framework from the command line

*Silicon Coppélia* is implemented as a model in the *Ptolemy* framework and the software distribution contains support to start the *Ptolemy* graphical interface and to run *Ptolemy* models from the command line:

* Create the *Silicon Coppélia* distribution by executing the gradle build from the root directory of the repository:

        > ./gradlew clean distZip

    This will create the distribution file the following distribution file:

        sico/build/distributions/sico-VERSION.zip

* Copy the generated zip file to a destination of your choice. Extracting the zip file will create a

        mydir/sico-VERSION

    folder.

* The extracted folder contains the following executable files:
    To run the graphical interface execute

        > ./mydir/sico-VERSION/bin/sico

    To execute an arbitrary *Ptolemy* model from the command line execute

        > ./mydir/sico-VERSION/bin/sicoCmd mymodel.xml

    To run the *Silicon Coppélia* model from the command line a json file containing the input to the model and a folder containing the necessary configuration files need to be specified as additional input parameters:

        > ./mydir/sico-VERSION/bin/sicoCmd -dataDir myconfigdir -input myinput.json silicon-coppelia.json.xml

    To avoid issues related to the path resolution of the files relative to the location were the command is executed it is recommended to use absolute paths in the above command.

## Running a scenario

The *Silicon Coppélia* software executes a single decision process that takes an input feature vector and creates an output action based on configuration parameters that are retrieved from configurations or external sources during the execution process.

The repository contains scripts to simulate a **scenario** with multiple steps, where each step is set up with different input features and configuration parameters and executes a single run of the decision process.

#### Setup of a scenario

The script to execute a scenario will take a template of the inputs and configurations for *Silicon Coppélia*, process the templates with parameter values defined for each step and execute the model for each step on the processed templates. To setup and run a sceanrio follow this steps:

* Create a top level folder for the scenario, e.g. *myscenario/*
* Create a folder with templates for the configuration and input files. An example with the files needed is included in the *execution/data_template* folder.
* For each step of the scenario create a subfolder with a common prefix, e.g. *myscenario/step_N/*, in the *mysceanrio/* folder. In each step folder create a file called *template_parameters.txt* defining the template parameters in the form *$PARAMETER_NAME=xyz*. Values must not be quoted or escaped. The prefix used by the script to select the step folders can be configured and is *step* by default.
* Run the *execution/scripts/scenario.py* script:

        > python scenario.py /mydir/sico-VERSION/examples/silicon-coppelia.json.xml /myscenario /mysceanrio/data_template --sico /mydir/sico-VERSION

    This will create a *myscenario/generated/* folder that contains the processed template files and a *result.txt* file with the results of the run for each step. For detailed information about configurable parameters of the script execute `> python scenario.py --help`.

If the setup and execution were successful, the overall directory structure should look e.g. like this:

        myscenario
        ├── data_template
        │   ├── action_goals.json
        │   ├── action_goals_meta.json
        │   ├── action_meta.json
        │   ├── actions.json
        │   ├── features_self.json
        │   ├── goal_meta.json
        │   ├── input.json
        │   └── self.json
        ├── generated
        │   ├── step_1
        │   │   ├── data
        │   │   │   ├── action_goals.json
        │   │   │   ├── action_goals_meta.json
        │   │   │   ├── action_meta.json
        │   │   │   ├── actions.json
        │   │   │   ├── features_self.json
        │   │   │   ├── goal_meta.json
        │   │   │   ├── input.json
        │   │   │   └── self.json
        │   │   └── result.txt
        │   └── step_2
        │       ├── data
        │       │   ├── action_goals.json
        │       │   ├── action_goals_meta.json
        │       │   ├── action_meta.json
        │       │   ├── actions.json
        │       │   ├── features_self.json
        │       │   ├── goal_meta.json
        │       │   ├── input.json
        │       │   └── self.json
        │       └── result.txt
        ├── step_1
        │   └── template_parameters.txt
        └── step_2
            └── template_parameters.txt


## Using a composite actor in an other Workspace

When exporting an actor to the library, layout and connections get lost in some cases. The best strategy to reuse the actor is to copy paste the actor into a new composite actor in the new workspace.
