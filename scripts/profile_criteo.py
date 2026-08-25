import csv
import json
import gzip
from collections import defaultdict

def profile_dataset(file_path, out_path, outcome_cols, feature_cols, treatment_col):
    with gzip.open(file_path, 'rt', encoding='utf-8') as f:
        reader = csv.reader(f)
        header = next(reader)
        
        row_count = 0
        missing = defaultdict(int)
        treatment_dist = defaultdict(int)
        
        # for continuous features/outcomes
        stats = defaultdict(lambda: {'count': 0, 'min': float('inf'), 'max': float('-inf'), 'sum': 0})
        
        for row in reader:
            if not row: continue
            row_count += 1
            for i, val in enumerate(row):
                if i >= len(header): continue
                col_name = header[i]
                if val == '' or val is None:
                    missing[col_name] += 1
                
                if col_name == treatment_col:
                    treatment_dist[val] += 1
                    
                if col_name in outcome_cols or col_name in feature_cols:
                    try:
                        v = float(val)
                        stats[col_name]['count'] += 1
                        stats[col_name]['sum'] += v
                        if v < stats[col_name]['min']: stats[col_name]['min'] = v
                        if v > stats[col_name]['max']: stats[col_name]['max'] = v
                    except ValueError:
                        pass

    outcomes = {}
    for col in outcome_cols:
        if col in stats:
            s = stats[col]
            outcomes[col] = {'min': s['min'], 'max': s['max'], 'mean': s['sum']/s['count'] if s['count'] > 0 else 0}
            
    features = {}
    for col in feature_cols:
        if col in stats:
            s = stats[col]
            features[col] = {'min': s['min'], 'max': s['max'], 'mean': s['sum']/s['count'] if s['count'] > 0 else 0}

    report = {
        'row_count': row_count,
        'col_count': len(header),
        'schema': {col: 'string/numeric' for col in header},
        'missing_values': dict(missing),
        'treatment_distribution': dict(treatment_dist),
        'outcome_distribution': outcomes,
        'feature_statistics': features
    }
    
    with open(out_path, 'w') as f:
        json.dump(report, f, indent=2)

if __name__ == '__main__':
    profile_dataset(
        'data/raw/criteo/criteo-research-uplift-v2.1.csv.gz', 
        'data/raw/criteo/profile.json',
        outcome_cols=['visit', 'conversion'],
        feature_cols=[f'f{i}' for i in range(12)],
        treatment_col='treatment'
    )
