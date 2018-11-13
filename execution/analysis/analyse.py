from pprint import pprint
import os
import json
from pandas.io.json import json_normalize

from data import load_data_frame

COL_MAP = {
    '$ACTION_AVOID_1': '$ACTION_AVOID_1',
    '$ACTION_AVOID_2': '$ACTION_AVOID_2',
    '$ACTION_GOAL_AV1_1': '$ACTION_GOAL_AV1_1',
    '$ACTION_GOAL_AV1_2': '$ACTION_GOAL_AV1_2',
    '$ACTION_GOAL_AV2_1': '$ACTION_GOAL_AV2_1',
    '$ACTION_GOAL_AV2_2': '$ACTION_GOAL_AV2_2',
    '$ACTION_GOAL_NEG1_1': '$ACTION_GOAL_NEG1_1',
    '$ACTION_GOAL_NEG1_2': '$ACTION_GOAL_NEG1_2',
    '$ACTION_GOAL_NEG2_1': '$ACTION_GOAL_NEG2_1',
    '$ACTION_GOAL_NEG2_2': '$ACTION_GOAL_NEG2_2',
    '$ACTION_GOAL_POS1_1': '$ACTION_GOAL_POS1_1',
    '$ACTION_GOAL_POS1_2': '$ACTION_GOAL_POS1_2',
    '$ACTION_GOAL_POS2_1': '$ACTION_GOAL_POS2_1',
    '$ACTION_GOAL_POS2_2': '$ACTION_GOAL_POS2_2',
    '$ACTION_NEG_1': '$ACTION_NEG_1',
    '$ACTION_NEG_2': '$ACTION_NEG_2',
    '$ACTION_POS_1': '$ACTION_POS_1',
    '$ACTION_POS_2': '$ACTION_POS_2',
    '$ENG_MIX_WEIGHT': 'eng.weight.mix',
    '$ENG_NEG_WEIGHT': 'eng.weight.neg',
    '$ENG_POS_WEIGHT': 'eng.weight.pos',
    '$FEATURE_1': '$FEATURE_1',
    '$FEATURE_1_AESTH_NEG': 'aest.player.neg',
    '$FEATURE_1_AESTH_POS': 'aest.player.pos',
    '$FEATURE_1_AFF_NEG': 'aff.player.neg',
    '$FEATURE_1_AFF_POS': 'aff.player.pos',
    '$FEATURE_1_EP_NEG': 'ep.player.neg',
    '$FEATURE_1_EP_POS': 'ep.player.pos',
    '$FEATURE_1_ETH_NEG': '$FEATURE_1_ETH_NEG',
    '$FEATURE_1_ETH_POS': '$FEATURE_1_ETH_POS',
    '$FEATURE_1_NEG': '$FEATURE_1_NEG',
    '$FEATURE_1_POS': '$FEATURE_1_POS',
    '$FEATURE_2': '$FEATURE_2',
    '$FEATURE_2_AESTH_NEG': '$FEATURE_2_AESTH_NEG',
    '$FEATURE_2_AESTH_POS': '$FEATURE_2_AESTH_POS',
    '$FEATURE_2_AFF_NEG': '$FEATURE_2_AFF_NEG',
    '$FEATURE_2_AFF_POS': '$FEATURE_2_AFF_POS',
    '$FEATURE_2_EP_NEG': '$FEATURE_2_EP_NEG',
    '$FEATURE_2_EP_POS': '$FEATURE_2_EP_POS',
    '$FEATURE_2_ETH_NEG': '$FEATURE_2_ETH_NEG',
    '$FEATURE_2_ETH_POS': '$FEATURE_2_ETH_POS',
    '$FEATURE_2_NEG': '$FEATURE_2_NEG',
    '$FEATURE_2_POS': '$FEATURE_2_POS',
    '$GOAL_1': 'goal.win',
    '$GOAL_1_AMBITION': 'goal.win.amb',
    '$GOAL_2': 'goal.loose',
    '$GOAL_2_AMBITION': 'goal.loose.amb',
    'Action': 'Action',
    'ActionTendencies.nil_feat2.nil_av2': 'ActionTendencies.nil_feat2.nil_av2',
    'ActionTendencies.nil_feat2.nil_neg2': 'ActionTendencies.nil_feat2.nil_neg2',
    'ActionTendencies.nil_feat2.nil_pos2': 'ActionTendencies.nil_feat2.nil_pos2',
    'ActionTendencies.player.bad move': 'at.player.neg',
    'ActionTendencies.player.give up': 'at.player.av',
    'ActionTendencies.player.good move': 'at.player.pos',
    'Engagement.nil_feat2.counter-indicative': 'Engagement.nil_feat2.counter-indicative',
    'Engagement.nil_feat2.indicative': 'Engagement.nil_feat2.indicative',
    'Engagement.player.counter-indicative': 'eng.player.neg',
    'Engagement.player.indicative': 'eng.player.pos',
    'EngagementTotal.counter-indicative': 'eng.neg',
    'EngagementTotal.indicative': 'eng.pos',
    'FeatureActions.nil_feat2': 'FeatureActions.nil_feat2',
    'FeatureActions.player': 'act.feat.player',
    'Relevance.nil_feat2.counter-indicative': 'Relevance.nil_feat2.counter-indicative',
    'Relevance.nil_feat2.indicative': 'Relevance.nil_feat2.indicative',
    'Relevance.player.counter-indicative': 'rel.player.neg',
    'Relevance.player.indicative': 'rel.player.pos',
    'RelevanceTotal.counter-indicative': 'rel.neg',
    'RelevanceTotal.indicative': 'rel.pos',
    'Satisfaction.nil_feat2': 'Satisfaction.nil_feat2',
    'Satisfaction.player': 'sat.player',
    'SatisfactionTotal': 'sat',
    'Similarity.nil_feat2.counter-indicative': 'Similarity.nil_feat2.counter-indicative',
    'Similarity.nil_feat2.indicative': 'Similarity.nil_feat2.indicative',
    'Similarity.player.counter-indicative': 'Similarity.player.counter-indicative',
    'Similarity.player.indicative': 'Similarity.player.indicative',
    'SimilarityTotal.counter-indicative': 'SimilarityTotal.counter-indicative',
    'SimilarityTotal.indicative': 'SimilarityTotal.indicative',
    'Tradeoff.nil_feat2': 'Tradeoff.nil_feat2',
    'Tradeoff.player': 'tradeoff.player',
    'TradeoffTotal': 'tradeoff',
    'UseIntentions.nil_feat2.counter-indicative': 'UseIntentions.nil_feat2.counter-indicative',
    'UseIntentions.nil_feat2.indicative': 'UseIntentions.nil_feat2.indicative',
    'UseIntentions.player.counter-indicative': 'ui.player.neg',
    'UseIntentions.player.indicative': 'ui.player.pos',
    'UseIntentionsTotal.counter-indicative': 'ui.neg',
    'UseIntentionsTotal.indicative': 'ui.pos',
    'Valence.nil_feat2.counter-indicative': 'Valence.nil_feat2.counter-indicative',
    'Valence.nil_feat2.indicative': 'Valence.nil_feat2.indicative',
    'Valence.player.counter-indicative': 'val.player.neg',
    'Valence.player.indicative': 'val.player.pos',
    'ValenceTotal.counter-indicative': 'val.neg',
    'ValenceTotal.indicative': 'val.pos',
    'FeatureSatisfaction.positive': 'sat.feat.pos',
    'FeatureSatisfaction.negative': 'sat.feat.neg',
    'FeatureSatisfaction.avoid': 'sat.feat.av',
    'FeatureSatisfaction.change': 'sat.feat.cha',
    'FeatureSatisfaction.nil': 'sat.feat.nil'
}

def tictactoe_win(data_frame):
    column_filter = ['Action', 'goal.win.amb', 'goal.loose.amb',
            'at.player.pos', 'at.player.neg', 'at.player.av',
            'ui.player.pos', 'ui.player.neg', 'ui.pos', 'ui.neg','sat.player']

    data = data_frame.loc['win']
    data = data.filter(column_filter)
    print(data)
    data.to_csv('tictactoe_win.csv')

def tictactoe_loose(data_frame):
    column_filter = ['Action', 'goal.win.amb', 'goal.loose.amb',
            'at.player.pos', 'at.player.neg', 'at.player.av',
            'ui.player.pos', 'ui.player.neg', 'ui.pos', 'ui.neg','sat.player']

    data = data_frame.loc['loose']
    data = data.filter(column_filter)
    print(data)
    data.to_csv('tictactoe_loose.csv')

def tictactoe_for_money(data_frame):
    column_filter = ['Action', 'goal.win.amb', 'goal.loose.amb',
            'at.player.pos', 'at.player.neg', 'at.player.av',
            'ui.player.pos', 'ui.player.neg', 'ui.pos', 'ui.neg','sat.player']

    data = data_frame.loc['for_money']
    data = data.filter(column_filter)
    print(data)
    data.to_csv('tictactoe_for_money.csv')

def tictactoe_involved(data_frame):
    column_filter = ['Action', 'goal.win.amb', 'goal.loose.amb',
            'aest.player.pos', 'aest.player.neg',
            'rel.player.pos', 'rel.player.neg',
            'val.player.pos', 'val.player.neg',
            'eng.player.pos', 'eng.player.neg',
            'sat.feat.pos', 'sat.feat.neg' ]

    data = data_frame.loc['involved']
    data = data.filter(column_filter)
    print(data)
    data.to_csv('tictactoe_involved.csv')

def tictactoe_balanced(data_frame):
    column_filter = ['Action', 'goal.win.amb', 'goal.loose.amb',
            'aest.player.pos', 'aest.player.neg',
            'rel.player.pos', 'rel.player.neg',
            'val.player.pos', 'val.player.neg',
            'eng.player.pos', 'eng.player.neg',
            'sat.feat.pos', 'sat.feat.neg' ]

    data = data_frame.loc['balanced']
    data = data.filter(column_filter)
    print(data)
    data.to_csv('tictactoe_balanced.csv')


if __name__ == '__main__':
    import pandas as pd

    pd.set_option('display.width', 180)
    pd.set_option('display.max_columns', 180)

    data = load_data_frame("/Users/tkb/automatic/workspaces/java/sico/silicon-copp-lia/execution/scenarios/pub_tictactoe")
    data = data.rename(columns=COL_MAP)

    print("")
    print('######################')
    print("# Scenario: Win")
    print('######################')
    print("")
    tictactoe_win(data)

    print("")
    print('######################')
    print("# Scenario: Loose")
    print('######################')
    print("")
    tictactoe_loose(data)

    print("")
    print('######################')
    print("# Scenario: For money")
    print('######################')
    print("")
    tictactoe_for_money(data)

    print("")
    print('######################')
    print("# Scenario: Involved")
    print('######################')
    print("")
    tictactoe_involved(data)

    print("")
    print('######################')
    print("# Scenario: Balanced")
    print('######################')
    print("")
    tictactoe_balanced(data)
