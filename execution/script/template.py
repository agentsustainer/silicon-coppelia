import logging
import os
import sys
from collections import OrderedDict
from pprint import pprint, pformat

logger = logging.getLogger()
logger.setLevel(logging.DEBUG)

def process_template(template_path, parameter_path, output_path):
    logger.info("Processing template " + template_path + " to " + output_path)

    with open(parameter_path) as parameter_file:
        sorted_lines = sorted( [ (__parseKey(line), __parseValue(line))
            for line in parameter_file ], reverse = True )
        parameters = OrderedDict(sorted_lines)

    logger.info("Read parameters from template")
    logger.debug(pformat([ (k,v) for k, v in parameters.items() ]))

    for file in os.listdir(template_path):
        current = os.path.join(template_path, file)
        output = os.path.join(output_path, file)
        print(current)
        print(parameter_path)
        if not __samefile(output, parameter_path) and os.path.isfile(current):
            logger.info("Processing " + current + " to " + output)
            __processFile(current, output, parameters)

    logger.info("Processed template " + template_path + " to " + output_path)


def __parseKey(line):
    return line.strip().split('=')[0]

def __parseValue(line):
    return line.strip().split('=')[1]

def __processFile(path, output_path, parameters):
    with open(path, 'r') as input, open(output_path, 'w') as output:
        processed = ( __replace(line , parameters) for line in input )
        for line in processed:
            output.write(line)

def __samefile(line, parameters):
    try:
        return os.path.samefile(output, parameter_path)
    except:
        return False

def __replace(line, parameters):
    for key, val in parameters.items():
        line = line.replace(key, val)

    return line

if __name__ == '__main__':
    ch = logging.StreamHandler(sys.stdout)
    ch.setLevel(logging.DEBUG)
    formatter = logging.Formatter('%(asctime)s - %(name)s - %(levelname)s - %(message)s')
    ch.setFormatter(formatter)
    logger.addHandler(ch)

    processTemplate("../data_template",
        "../scenarios/scenario_1/step_1/template_parameters.txt",
        "../scenarios/scenario_1/step_1")
