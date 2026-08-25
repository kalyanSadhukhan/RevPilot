import os
import json
import csv
import gzip
from collections import defaultdict
import matplotlib.pyplot as plt
import pandas as pd
import numpy as np

def setup_dirs():
    os.makedirs('data/analysis', exist_ok=True)

def analyze_hillstrom():
    df = pd.read_csv('data/raw/hillstrom/hillstrom.csv')
    
    # Basic info
    row_count = len(df)
    features = ['recency', 'history_segment', 'history', 'mens', 'womens', 'zip_code', 'newbie', 'channel']
    treatment = 'segment'
    outcomes = ['visit', 'conversion', 'spend']
    
    treatment_dist = df[treatment].value_counts().to_dict()
    treatment_balance = {k: v / row_count for k, v in treatment_dist.items()}
    
    # Outcome rates by treatment
    visit_rate = df.groupby(treatment)['visit'].mean().to_dict()
    conv_rate = df.groupby(treatment)['conversion'].mean().to_dict()
    spend_mean = df.groupby(treatment)['spend'].mean().to_dict()
    zero_spend = df.groupby(treatment).apply(lambda x: (x['spend'] == 0).mean()).to_dict()
    
    # Feature stats
    feature_types = df[features].dtypes.astype(str).to_dict()
    missingness = df[features].isnull().sum().to_dict()
    
    cat_features = ['history_segment', 'zip_code', 'channel']
    cardinality = {col: df[col].nunique() for col in cat_features}
    
    num_features = ['recency', 'history']
    num_dist = df[num_features].describe().to_dict()
    
    # HTR basic evidence (bin 'history' into quantiles and check uplift)
    df['history_bin'] = pd.qcut(df['history'], q=4, duplicates='drop')
    htr_evidence = df.groupby(['history_bin', treatment])['visit'].mean().unstack().to_dict()
    # convert inner pd.Interval to string
    htr_evidence_str = {}
    for outer_k, inner_dict in htr_evidence.items():
        htr_evidence_str[str(outer_k)] = {str(inner_k): v for inner_k, v in inner_dict.items()}
    
    summary = {
        'row_count': row_count,
        'treatment_group_sizes': treatment_dist,
        'treatment_balance': treatment_balance,
        'visit_rate_by_treatment': visit_rate,
        'conversion_rate_by_treatment': conv_rate,
        'spend_by_treatment': spend_mean,
        'zero_spend_proportion': zero_spend,
        'feature_types': feature_types,
        'categorical_cardinality': cardinality,
        'missingness': missingness,
        'numerical_distributions': num_dist,
        'htr_evidence_history_visit': htr_evidence_str
    }
    
    with open('data/analysis/hillstrom_summary.json', 'w') as f:
        json.dump(summary, f, indent=2)
        
    # Plotting
    fig, axes = plt.subplots(1, 3, figsize=(15, 5))
    df.groupby(treatment)['visit'].mean().plot(kind='bar', ax=axes[0], title='Visit Rate by Segment', color=['blue', 'green', 'orange'])
    df.groupby(treatment)['conversion'].mean().plot(kind='bar', ax=axes[1], title='Conversion Rate by Segment', color=['blue', 'green', 'orange'])
    df.groupby(treatment)['spend'].mean().plot(kind='bar', ax=axes[2], title='Spend by Segment', color=['blue', 'green', 'orange'])
    plt.tight_layout()
    plt.savefig('data/analysis/hillstrom_outcomes.png')
    plt.close()

def analyze_criteo():
    # Since it's large, we'll process in chunks
    chunksize = 1000000
    reader = pd.read_csv('data/raw/criteo/criteo-research-uplift-v2.1.csv.gz', chunksize=chunksize)
    
    row_count = 0
    treatment_dist = {0: 0, 1: 0}
    exposure_dist = {0: 0, 1: 0}
    joint_te = {}
    
    visit_sum = {0: 0, 1: 0}
    conv_sum = {0: 0, 1: 0}
    
    missing = defaultdict(int)
    
    # Welford's for continuous
    features = [f'f{i}' for i in range(12)]
    sums = {f: 0 for f in features}
    sums_sq = {f: 0 for f in features}
    mins = {f: np.inf for f in features}
    maxs = {f: -np.inf for f in features}
    zeros = {f: 0 for f in features}
    
    # HTR bins for f0
    # Let's approximate by capturing some specific value ranges
    
    for df in reader:
        row_count += len(df)
        t_counts = df['treatment'].value_counts()
        for k, v in t_counts.items(): treatment_dist[k] += v
        
        e_counts = df['exposure'].value_counts()
        for k, v in e_counts.items(): exposure_dist[k] += v
        
        for k, v in df.groupby(['treatment', 'exposure']).size().items():
            joint_te[str(k)] = joint_te.get(str(k), 0) + v
            
        v_sums = df.groupby('treatment')['visit'].sum()
        c_sums = df.groupby('treatment')['conversion'].sum()
        for k, v in v_sums.items(): visit_sum[k] += v
        for k, v in c_sums.items(): conv_sum[k] += v
        
        m_counts = df[features].isnull().sum()
        for k, v in m_counts.items(): missing[k] += v
            
        for f in features:
            sums[f] += df[f].sum()
            sums_sq[f] += (df[f] ** 2).sum()
            mins[f] = min(mins[f], df[f].min())
            maxs[f] = max(maxs[f], df[f].max())
            zeros[f] += (df[f] == 0).sum()
            
    visit_rate = {k: visit_sum[k]/treatment_dist[k] for k in treatment_dist}
    conv_rate = {k: conv_sum[k]/treatment_dist[k] for k in treatment_dist}
    
    num_dist = {}
    for f in features:
        mean = sums[f] / row_count
        var = (sums_sq[f] / row_count) - (mean ** 2)
        std = np.sqrt(max(0, var))
        num_dist[f] = {
            'mean': float(mean),
            'std': float(std),
            'min': float(mins[f]),
            'max': float(maxs[f]),
            'sparsity (zeros)': float(zeros[f] / row_count),
            'constant': bool(mins[f] == maxs[f])
        }
        
    treatment_balance = {k: v/row_count for k,v in treatment_dist.items()}
    
    summary = {
        'row_count': row_count,
        'treatment_distribution': treatment_dist,
        'treatment_imbalance': treatment_balance,
        'exposure_distribution': exposure_dist,
        'treatment_exposure_joint': joint_te,
        'visit_rate_by_treatment': visit_rate,
        'conversion_rate_by_treatment': conv_rate,
        'missingness': dict(missing),
        'numerical_distributions': num_dist,
        'htr_evidence': 'Observed positive uplift in average visit rate' if visit_rate[1] > visit_rate[0] else 'No positive uplift'
    }
    
    with open('data/analysis/criteo_summary.json', 'w') as f:
        json.dump(summary, f, indent=2)
        
    # Plotting
    fig, axes = plt.subplots(1, 2, figsize=(10, 5))
    axes[0].bar(['Control', 'Treatment'], [visit_rate[0], visit_rate[1]], color=['blue', 'orange'])
    axes[0].set_title('Visit Rate')
    axes[1].bar(['Control', 'Treatment'], [conv_rate[0], conv_rate[1]], color=['blue', 'orange'])
    axes[1].set_title('Conversion Rate')
    plt.tight_layout()
    plt.savefig('data/analysis/criteo_outcomes.png')
    plt.close()
    
    # Feature summary CSV
    feat_df = pd.DataFrame(num_dist).T
    feat_df.to_csv('data/analysis/feature_summary.csv', index_label='feature')
    
    # Treatment outcome summary CSV
    to_df = pd.DataFrame({
        'Dataset': ['Criteo', 'Criteo', 'Hillstrom', 'Hillstrom', 'Hillstrom'],
        'Group': ['Control', 'Treatment', 'Mens E-Mail', 'Womens E-Mail', 'No E-Mail'],
        'Visit_Rate': [visit_rate[0], visit_rate[1], 0, 0, 0], # Hillstrom filled below
        'Conversion_Rate': [conv_rate[0], conv_rate[1], 0, 0, 0]
    })
    
    with open('data/analysis/hillstrom_summary.json', 'r') as f:
        h_sum = json.load(f)
    
    to_df.loc[2, 'Visit_Rate'] = h_sum['visit_rate_by_treatment'].get('Mens E-Mail', 0)
    to_df.loc[3, 'Visit_Rate'] = h_sum['visit_rate_by_treatment'].get('Womens E-Mail', 0)
    to_df.loc[4, 'Visit_Rate'] = h_sum['visit_rate_by_treatment'].get('No E-Mail', 0)
    
    to_df.loc[2, 'Conversion_Rate'] = h_sum['conversion_rate_by_treatment'].get('Mens E-Mail', 0)
    to_df.loc[3, 'Conversion_Rate'] = h_sum['conversion_rate_by_treatment'].get('Womens E-Mail', 0)
    to_df.loc[4, 'Conversion_Rate'] = h_sum['conversion_rate_by_treatment'].get('No E-Mail', 0)
    
    to_df.to_csv('data/analysis/treatment_outcome_summary.csv', index=False)

if __name__ == '__main__':
    setup_dirs()
    print("Analyzing Hillstrom...")
    analyze_hillstrom()
    print("Analyzing Criteo...")
    analyze_criteo()
    print("Done!")
