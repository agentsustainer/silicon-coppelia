from pprint import pprint
import os
import json
from pandas.io.json import json_normalize

def load_data_frame(path):
    results = data_dict_to_data_frame(get_results(path))
    parameters = data_dict_to_data_frame(get_parameters(path))

    return results.join(parameters)

def get_results(path):
    tree = ( (dir, file) for dir, _, files in os.walk(path) for file in files if file == "result.txt" )

    return { path_to_id(dir, path): parse_result(dir, file) for dir, file in tree }

def get_parameters(path):
    tree = ( (dir, file) for dir, _, files in os.walk(path) for file in files if file == "template_parameters.txt" )

    return { path_to_id(dir, path): parse_parameters(dir, file) for dir, file in tree }

def parse_result(dir, file):
    with open(os.path.join(dir, file), 'r') as f:
        return json.load(f)

def parse_parameters(dir, file):
    with open(os.path.join(dir, file), 'r') as f:
        return { key: parse_value(value) for key, value in ( line.strip().split("=") for line in f ) }

def parse_value(val):
    try:
        return float(val)
    except ValueError:
        return val

def path_to_id(path, basePath):
    return tuple( part for part in os.path.relpath(path, basePath).split(os.sep) if part != 'generated' )

def data_dict_to_data_frame(data_dict):
    for key in data_dict:
        data_dict[key]["scenario"] = ','.join(key[:-1])
        data_dict[key]["step"] = key[-1]
    data_frame = json_normalize([ data_dict[key] for key in data_dict ])
    data_frame.set_index(["scenario", "step"], inplace=True)
    data_frame.sort_index(inplace=True)

    return data_frame


if __name__ == '__main__':
    results, parameters = load_data_frame("/Users/tkb/automatic/workspaces/java/sico/silicon-copp-lia/execution/scenarios/pub_tictactoe")

    pprint(results.join(parameters).columns)
    pprint(results.join(parameters).filter(['Action']))
