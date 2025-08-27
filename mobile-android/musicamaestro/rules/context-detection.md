# DETECCIÓN DE CONTEXTO

## AUTO-DETECCIÓN:
- **Frontend**: *.jsx, *.tsx, *.vue, *.css → Activar UX Reviewer
- **Backend**: *.py, *.js, *.go, *.java → Full pipeline
- **Database**: *.sql, migrations/ → Database Reviewer
- **API**: swagger.*, routes/, controllers/ → API Validator
- **Config**: *.json, *.yaml, *.toml → Dependencies Auditor

## MÉTRICAS PARA DECISIÓN:
- Archivo < 50 líneas → Solo Security + Bugs
- Archivo > 500 líneas → Chunking automático
- Cambio < 10 líneas → Modo incremental
- Cambio > 100 líneas → Full análisis