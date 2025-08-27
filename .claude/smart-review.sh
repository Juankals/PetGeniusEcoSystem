#!/bin/bash
# INTELLIGENT CODE REVIEW EXECUTION SCRIPT

# Dynamic agent selection based on project context
analyze_project_context() {
    local project_type=""
    local risk_level=""
    local change_scope=""
    
    # Detect project type
    if [[ -f "package.json" ]] && grep -q "react\|vue\|angular" package.json; then
        project_type="frontend"
    elif [[ -f "requirements.txt" ]] || [[ -f "setup.py" ]] || [[ -f "go.mod" ]]; then
        project_type="backend"
    elif [[ -d "database" ]] || find . -name "*.sql" -o -name "*migration*" | head -1; then
        project_type="database"
    fi
    
    # Assess risk level
    if find . -name "*auth*" -o -name "*security*" -o -name "*admin*" | head -1; then
        risk_level="critical"
    elif [[ $(find . -name "*.js" -o -name "*.py" | wc -l) -gt 50 ]]; then
        risk_level="high"
    else
        risk_level="normal"
    fi
    
    echo "$project_type,$risk_level"
}

# Execute agents based on intelligent selection
execute_pipeline() {
    local context=$(analyze_project_context)
    local project_type=$(echo $context | cut -d',' -f1)
    local risk_level=$(echo $context | cut -d',' -f2)
    
    echo "🔍 Project Context: $project_type (Risk: $risk_level)"
    
    # Always run security first for critical projects
    if [[ "$risk_level" == "critical" ]]; then
        echo "🚨 Critical security analysis required"
        claude-task security-reviewer --priority=critical
        claude-task bug-finder --focus=security
    fi
    
    # Context-specific pipeline
    case "$project_type" in
        "frontend")
            claude-task ux-reviewer --comprehensive
            claude-task performance-optimizer --frontend
            claude-task api-contract-validator --client-side
            ;;
        "backend") 
            claude-task performance-optimizer --backend
            claude-task database-schema-reviewer --if-present
            claude-task api-contract-validator --server-side
            ;;
        "database")
            claude-task database-schema-reviewer --comprehensive
            claude-task performance-optimizer --queries
            claude-task security-reviewer --data-access
            ;;
        *)
            claude-task tech-lead-advisor --general-guidance
            claude-task code-simplifier --maintenance
            ;;
    esac
    
    # Always finish with documentation for public APIs
    if find . -name "*api*" -o -name "*public*" | head -1; then
        claude-task code-documenter --public-api
    fi
}

execute_pipeline