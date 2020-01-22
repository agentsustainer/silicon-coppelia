#!/bin/bash

set -e

cd ..

base="$(pwd)"

cd -

bin="$base/bin"
model="$base/sico/examples/silicon-coppelia.pub.xml"
scenario="$base/execution/scenarios/pub_eyesight"
template="$scenario/data_template"

cd script

echo "python scenario.py --sico="$bin" $model $scenario $template"
python scenario.py --sico="$bin" "$model" "$scenario" "$template"

cd -
