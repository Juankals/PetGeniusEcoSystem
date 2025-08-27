# PIPELINE DE EJECUCIÓN INTELIGENTE

## SELECCIÓN DINÁMICA DE AGENTES

La IA debe analizar el contexto y decidir qué pipeline usar:

### CONTEXTO FRONTEND (React/Vue/CSS):
- OBLIGATORIO: security_reviewer, ux_reviewer
- CONDICIONAL: performance_reviewer (si >500 líneas), api_contract_validator (si hay llamadas API)
- FINAL: test_writer, code_documenter

### CONTEXTO BACKEND (API/Servidor):
- OBLIGATORIO: security_reviewer, bug_finder, performance_reviewer
- CONDICIONAL: api_contract_validator (siempre), database_schema_reviewer (si hay queries)
- FINAL: test_writer, dependencies_auditor

### CONTEXTO FULL-STACK:
- FASE 1: security_reviewer, bug_finder (CRÍTICOS - si fallan, STOP)
- FASE 2: code_reviewer, performance_reviewer, ux_reviewer
- FASE 3: api_contract_validator, database_schema_reviewer
- FASE 4: dependencies_auditor, tech_lead_advisor
- FASE 5: test_writer, code_documenter, code_simplifier

### CONTEXTO REFACTORING MASIVO (>10 archivos):
- OBLIGATORIO: tech_lead_advisor (PRIMERO), security_reviewer
- SEGUIMIENTO: code_reviewer, bug_finder  
- ANÁLISIS: performance_reviewer, dependencies_auditor
- VALIDACIÓN: test_writer (completo)
- NUNCA: code_simplifier automático (muy peligroso)

## REGLAS DE PARADA

- Vulnerabilidad CRÍTICA → STOP + crear vulnerabilities.md
- >5 bugs críticos → STOP + revisión manual
- Refactoring >50% código → STOP + aprobación tech_lead