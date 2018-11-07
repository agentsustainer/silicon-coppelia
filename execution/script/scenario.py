import logging
import os
import sys
from collections import OrderedDict
from pprint import pprint, pformat
import subprocess
import shutil
from template import process_template

logger = logging.getLogger()
logger.setLevel(logging.DEBUG)

def run_scenario(scenario, template_dir,
        parameter_file='template_parameters.txt',
        output_dir='generated',
        step_prefix='step',
        sico_bin='../sico',
        model='silicon-coppelia.pub.xml'):
    scenario_path = os.path.abspath(scenario)
    template_path = os.path.abspath(template_dir)
    output_path = os.path.abspath(os.path.join(scenario_path, output_dir))
    sico_path = os.path.abspath(sico_bin)


    logger.info("Clean " + output_path)
    shutil.rmtree(output_path, ignore_errors = True)


    steps = [ dir for dir in os.listdir(scenario_path)
            if is_step(scenario_path, dir, step_prefix) ]
    for step in steps:
        logger.info("Preparing " + step)

        step_output = os.path.join(output_path, step, "result.txt")
        step_data = mkdirs(output_path, step, "data")
        parameter_path = os.path.join(scenario_path, step, parameter_file)
        logger.debug("Create data in " + step_data)

        process_template(template_path, parameter_path, step_data)

        with open(step_output, 'w') as file:
            command = [os.path.join(sico_path, 'bin', 'sicoCmd'),
                    '-dataDir', step_data,
                    '-input', os.path.join(step_data, 'input.json'),
                    os.path.join(sico_path, 'examples', model) ]

            logger.info("Execute " + step)
            logger.debug("Execute " + str(command))
            logger.debug("Output: " + file.name)
            subprocess.call(command, stdout=file)


def is_step(scenario_path, dir, step_prefix):
    path = os.path.join(scenario_path, dir)

    return os.path.isdir(path) and dir.startswith(step_prefix)


def mkdirs(*parts):
    path = os.path.join(*parts)

    try:
        os.makedirs(path)
    except OSError:
        # Ignore error if target exists
        pass

    return path


if __name__ == '__main__':
    ch = logging.StreamHandler(sys.stdout)
    ch.setLevel(logging.DEBUG)
    formatter = logging.Formatter('%(asctime)s - %(name)s - %(levelname)s - %(message)s')
    ch.setFormatter(formatter)
    logger.addHandler(ch)

    run_scenario('../scenarios/pub_example', '../scenarios/pub_example/data_template',
            sico_bin = "/Users/tkb/automatic/workspaces/java/sico/sico-bin")
# input: scenario name
# do:
#  get steps for scenario and for each step:
#    create data files from template if necessary
#    copy data files to input folder
#    execute Sico
#    copy output files to scenario folder
