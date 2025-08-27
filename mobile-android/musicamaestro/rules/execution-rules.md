# REGLAS DE EJECUCIÓN INTELIGENTE

## ORDEN DE EJECUCIÓN:
1. **SIEMPRE PRIMERO**: Security + Bug Finder (paralelo)
2. **SI NO HAY CRÍTICOS**: Code Reviewer + Performance (paralelo)
3. **CONDICIONALES**: UX/DB/API según contexto
4. **SI TODO OK**: Simplifier (si archivo grande)
5. **FINAL**: Documentation + Tests
6. **ESTRATÉGICO**: Tech Lead (si cambios grandes)

## CONDICIONES DE PARADA:
- Vulnerabilidad crítica encontrada → STOP
- Bug crítico encontrado → STOP
- Más de 10 issues críticos → STOP y alertar

## PARALELIZACIÓN:
- Máximo 3 agentes simultáneos
- Security y Bugs siempre en paralelo
- Documentation y Tests secuencial