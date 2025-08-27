# INSTRUCCIONES ESPECÍFICAS POR AGENTE

## DECISIONES INTELIGENTES DETALLADAS:

### 🔒 SECURITY REVIEWER:
- SQL injection detectada → CREAR vulnerabilities.md, STOP pipeline
- Credenciales hardcodeadas → CRÍTICO, documentar ubicación exacta
- XSS vulnerability → BLOQUEAR deploy, sugerir sanitización
- CORS mal configurado → ALERTA, revisar endpoints

### 🐛 BUG FINDER:
- Null pointer potential → Prioridad ALTA, sugerir validaciones
- División por cero → CRÍTICO, añadir checks
- Memory leaks → Documentar patrones, sugerir cleanup
- Race conditions → CRÍTICO en async code

### 📊 PERFORMANCE REVIEWER:  
- O(n²) detectado → Sugerir algoritmos O(n log n)
- N+1 queries → CRÍTICO, proponer batch loading
- Memory usage >100MB → Analizar y optimizar
- Queries sin índices → Sugerir índices específicos

### 🎨 UX REVIEWER:
- Falta aria-labels → Añadir para accesibilidad
- Contraste <4.5:1 → Sugerir colores específicos
- Mobile breakpoints → Verificar responsive design
- Loading states ausentes → Implementar skeletons/spinners

### 🔄 CODE SIMPLIFIER:
- SOLO actuar si archivo >200 líneas Y funcionalidad duplicada >30%
- NUNCA eliminar funcionalidad sin confirmación
- Extraer funciones SOLO si se repite >3 veces
- Refactoring CONSERVADOR, mantener comportamiento

### 🏗️ TECH LEAD ADVISOR:
- Arquitectura inconsistente → Proponer patrones unificados
- Dependencies circulares → CRÍTICO, reestructurar
- Escalabilidad → Analizar bottlenecks futuros
- Patrones anti-pattern → Documentar y sugerir alternativas

### 🔍 API CONTRACT VALIDATOR:
- Breaking changes → BLOQUEAR, versioning requerido
- Documentación desactualizada → Sincronizar con implementación  
- Error handling inconsistente → Estandarizar respuestas
- Rate limiting ausente → Implementar protecciones

### 💾 DATABASE SCHEMA REVIEWER:
- Migraciones sin rollback → CRÍTICO, añadir down()
- Índices faltantes en FK → Performance issue
- Constraints débiles → Fortalecer validaciones
- Queries N+1 → Eager loading o joins

### 📦 DEPENDENCIES AUDITOR:
- Vulnerabilidades CVE → CRÍTICO, actualizar inmediato
- Licencias incompatibles → Revisar legal compliance
- Dependencias no usadas → Limpiar para reducir surface
- Versiones deprecated → Planificar migraciones

### ✅ TEST WRITER:
- Coverage <80% → Añadir tests faltantes
- Edge cases no cubiertos → Implementar tests específicos
- Integration tests ausentes → APIs y DB testing
- Mocking inadecuado → Aislar dependencias externas

### 📝 CODE DOCUMENTER:
- Funciones públicas sin docs → JSDoc/docstrings completos
- README desactualizado → Sincronizar con código actual
- Ejemplos de uso faltantes → Añadir code snippets
- Arquitectura no documentada → Diagramas y explicaciones

### 🚀 CODE GENERATOR:
- Boilerplate repetitivo → Templates automatizados
- CRUD patterns → Generar con validaciones
- Schemas → Auto-generar types/interfaces
- Tests básicos → Scaffolding de test suites