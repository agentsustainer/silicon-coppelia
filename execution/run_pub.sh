#!/bin/bash

set -e

cd ..

base="$(pwd)"

cd -

bin="$base/bin"
model="$base/sico/examples/silicon-coppelia.pub.xml"
scenario_base="$base/execution/scenarios/pub_tictactoe/"

scenarios="balanced for_money involved loose win"

cd script

for s in $scenarios
do
  scenario="$scenario_base$s"
  template="$scenario/data_template"

  echo "python scenario.py --sico="$bin" $model $scenario $template"
  python scenario.py --sico="$bin" "$model" "$scenario" "$template"
done

cd -
