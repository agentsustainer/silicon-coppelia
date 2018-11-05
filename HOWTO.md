Silicon Coppélia
================

*Silicon Coppélia* is a software for modeling affective decision making.

## Invoking models from the command line

*Silicon Coppélia* is implemented as a model in the *Ptolemy* framework and the software distribution contains support to start the *Ptolemy* graphical interface and to run *Ptolemy* models from the command line:
* Create the *Silicon Coppélia* distribution by executing the gradle build from the root directory of the repository:
```
> ./gradlew clean distZip
```
This will create the distribution file the following distribution file:
```
sico/build/distributions/sico-0.1-SNAPSHOT.zip
```
* Copy the generated zip file to a destination of your choice. Extracting the zip file will create a
```
mysicodir/sico-0.1-SNAPSHOT
```
folder
* The extracted folder contains the following executeable files:
  * to run the graphical interface execute
    ```
    mysicodir/bin/sico
    ```
  * to execute an arbitrary *Ptolemy* model from the command line execute
    ```
    mysicodir/sico-0.1-SNAPSHOT/bin/sicoCmd mymodel.xml
    ```
  * to run the *Silicon Coppélia* model from the command line a json file containing the input to the model and a folder containing the necessary configuration files need to be specified as additional input parameters (Get this to work!):
  ```
  > ./mysicodir/bin/sicoCmd -dataDir myconfigdir -input myinput.json silicon-coppelia.json.xml
  ```

## Running a scenario

The *Silicon Coppélia* software executes a single decision process that takes an input feature vector and creates an output action based on configuration parameters that are retrieved from configurations or external sources during the execution process.

The repository contains scripts to simulate a **scenario** with multiple steps, where each step is set up with different input features and configuration parameters and executes a single run of the decision process.

#### Setup of a scenario

* Create a top level folder for the scenario, e.g. `myscenario`
* Create a folder with templates for the configuration and input files, an
example is included in the `execution/data_template` folder
* For each step of the scenario create a subfolder `myscenario/step_N` that
includes a file defining the template parameters in the from
$PARAMETER_NAME=xyz
Values must not be quoted or escaped. The prefix of the step folders can be
configured and is step by default.
* Run the `execution/scripts/scenario.py` script (with python3! Instructions):
`> python scenario.py`
Define:
scenario: myscenario
template_dir, mytemplatedir
sico_bin='../sico', mysicodir
parameter_file='template_parameters.txt', parameter file name
output_dir='generated',
step_prefix='step',
model='silicon-coppelia.json.xml'
Running the script from the scripts folder?
`python scenario.py`
will create a `myscenario>generated` folder that contains
the processed template files and a result.txt file with the results or the run.

## Using a composite actor in an other Workspace

When exporting an actor to the library, layout and connections get lost in some
cases. The best strategy to reuse the actor is to copy paste the actor into a
new composite actor in the new workspace.
