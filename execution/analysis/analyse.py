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
    '$ENG_MIX_WEIGHT': '$ENG_MIX_WEIGHT',
    '$ENG_NEG_WEIGH': '$ENG_NEG_WEIGH',
    '$ENG_POS_WEIGHT': '$ENG_POS_WEIGHT',
    '$FEATURE_1': '$FEATURE_1',
    '$FEATURE_1_AESTH_NEG': '$FEATURE_1_AESTH_NEG',
    '$FEATURE_1_AESTH_POS': '$FEATURE_1_AESTH_POS',
    '$FEATURE_1_AFF_NEG': '$FEATURE_1_AFF_NEG',
    '$FEATURE_1_AFF_POS': '$FEATURE_1_AFF_POS',
    '$FEATURE_1_EP_NEG': '$FEATURE_1_EP_NEG',
    '$FEATURE_1_EP_POS': '$FEATURE_1_EP_POS',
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
    '$GOAL_1': 'goal1',
    '$GOAL_1_AMBITION': 'goal1.amb',
    '$GOAL_2': 'goal2',
    '$GOAL_2_AMBITION': 'goal2.amb',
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
    'ValenceTotal.indicative': 'val.pos'
}

def tictactoe_for_money(data_frame):
    column_filter = ['Action', 'goal1', 'goal1.amb', 'goal2', 'goal2.amb',
            'at.player.pos', 'at.player.neg', 'at.player.av',
            'ui.player.pos', 'ui.player.neg', 'ui.pos', 'ui.neg','sat.player']

    data = data_frame.loc['for_money']
    data = data.filter(column_filter)
    pprint(data)

def tictactoe_involved(data_frame):
    column_filter = ['Action', 'goal1', 'goal1.amb', 'goal2', 'goal2.amb',
            'rel.player.pos', 'rel.player.neg', 'rel.pos', 'rel.neg',
            'val.player.pos', 'val.player.neg', 'val.pos', 'val.neg',
            'eng.player.pos', 'eng.player.neg', 'eng.pos', 'eng.neg',
            'tradeoff.pos', 'tradeoff.neg', 'sat.player']

    data = data_frame.loc['involved']
    data = data.filter(column_filter)
    pprint(data)




if __name__ == '__main__':
    data = load_data_frame("/Users/tkb/automatic/workspaces/java/sico/silicon-copp-lia/execution/scenarios/pub_tictactoe")
    data = data.rename(columns=COL_MAP)

    print('######################')
    print("# Scenario: For money")
    print('######################')
    print("")
    tictactoe_for_money(data)
    print('######################')
    print("# Scenario: Involved")
    print('######################')
    print("")
    tictactoe_involved(data)
