# OPTIMIZACIÓN DE TOKENS

## ESTRATEGIAS:
1. NO re-analizar código sin cambios (usar hash)
2. Compartir AST parseado entre agentes
3. Límite 2000 tokens por agente
4. Agrupar issues similares
5. Output JSON estructurado > texto libre
6. Chunking para archivos > 500 líneas
7. Excluir: node_modules/, dist/, build/, *.min.js

## CACHÉ:
- TTL: 1 hora para análisis estáticos
- Invalidar si: archivo modificado o force refresh
- Guardar: hash de archivo + resultado análisis