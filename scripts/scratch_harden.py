import re
import os

files_to_check = [
    "PROJECT_SPEC.md", "DECISIONS.md", "GUARDRAILS.md", "DATA_POLICY.md", 
    "ASSUMPTIONS.md", "EVALUATION_POLICY.md", "ARCHITECTURE.md", 
    "ARCHITECTURE_DECISIONS.md", "COMPONENT_RESPONSIBILITIES.md", 
    "DOMAIN_MODEL.md", "SCHEMAS.md", "INTERFACES.md", "DATA_FLOW.md", 
    "FAILURE_POLICY.md", "IMPLEMENTATION_BLOCKERS.md", 
    "ECONOMIC_CONSISTENCY_AUDIT.md", "SPEC_HARDENING_AUDIT.md"
]

def replace_in_file(filename, replacements):
    if not os.path.exists(filename): return
    with open(filename, 'r') as f:
        content = f.read()
    
    new_content = content
    for pattern, repl in replacements:
        new_content = re.sub(pattern, repl, new_content, flags=re.IGNORECASE)
        
    if new_content != content:
        with open(filename, 'w') as f:
            f.write(new_content)
        print(f"Updated {filename}")

# Global replacements
replacements = [
    (r'confidence bounds or variance', 'confidence bounds'),
    (r'variance', 'uncertainty'), # Safe replace? We will be careful.
]

# Write a focused function to handle this carefully rather than blind regex.
