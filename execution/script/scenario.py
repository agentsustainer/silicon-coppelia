# -*- coding: utf-8 -*-

import logging
import os
import sys
from collections import OrderedDict
from pprint import pprint, pformat
import subprocess
import shutil
import json
import re
from template import process_template

logger = logging.getLogger()
logger.setLevel(logging.DEBUG)

def run_scenario(scenario=None, templates=None,
        parameter_file='template_parameters.txt',
        output_dir=None,
        step_prefix='step',
        sico_dir='../../bin',
        model='silicon-coppelia.pub.xml'):
    scenario_path = os.path.abspath(scenario)
    template_path = os.path.abspath(templates)
    output_path = os.path.abspath(output_dir) if output_dir is not None else \
            os.path.abspath(os.path.join(scenario_path, 'generated'))
    sico_path = os.path.abspath(sico_dir)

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

        # command = [os.path.join(sico_path, 'bin', 'sicoCmd'),
        #         '-dataDir', step_data,
        #         '-input', os.path.join(step_data, 'input.json'),
        #         os.path.join(sico_path, 'examples', model) ]
        #
        # logger.info("Execute " + step)
        # logger.debug("Execute " + str(command))
        #
        # resultString = subprocess.check_output(command).decode('ascii')
        # result = json.loads(re.findall('[{].*[}]', resultString)[0])
        #
        # with open(step_output, 'w') as file:
        #     logger.debug("Output: " + file.name)
        #     json.dump(result, file, indent=2)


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
    import argparse

    ch = logging.StreamHandler(sys.stdout)
    ch.setLevel(logging.INFO)
    formatter = logging.Formatter('%(asctime)s - %(name)s - %(levelname)s - %(message)s')
    ch.setFormatter(formatter)
    logger.addHandler(ch)

    parser = argparse.ArgumentParser(description='Run scenarios for Silicon Coppélia.',
            formatter_class=argparse.ArgumentDefaultsHelpFormatter)
    parser.add_argument('model',
                        help='the model file to run')
    parser.add_argument('scenario',
                        help='the directory containing the steps of the scenario')
    parser.add_argument('templates',
                        help='the directory containing the template files')
    parser.add_argument('--sico', default='../../bin', dest='sico_dir',
                        help='the directory containing the Silicon Coppélia binaries')
    parser.add_argument('--step-prefix', default='step', dest='step_prefix',
                        help='the common prefix of the step directories')
    parser.add_argument('--parameter-file', default='template_parameters.txt', dest='parameter_file',
                        help='the file name of the template parameter file')
    parser.add_argument('--output', dest='output_dir',
                        help='the common prefix of the step directories')
    args = parser.parse_args()

    run_scenario(**vars(args))
