###Sebástian Marquez Hoyos###

# Plan de Trabajo y Commits del Proyecto B-Tree

## Persona 1: Estructura Base del Árbol B (Commits 1, 2, 7)

### 1. Diseño de estructuras fundamentales (10%)
- Implementar traits y clases base: `BTreeNode`, `BTreeLeaf`, `BTreeInternal`, `BTreeRoot`
- Definir parámetros de grado mínimo (`t`) y propiedades de nodos
- Crear sistema de validación de propiedades del B-tree (balance, orden)
- **Commit message:** `feat(structure): define clases base y traits para B-tree inmutable`

### 2. Implementación de búsqueda recursiva (20%)
- Desarrollar algoritmo de búsqueda siguiendo especificación de Cormen
- Manejar casos: árbol vacío, raíz-hoja, múltiples niveles
- Crear pruebas unitarias para diferentes escenarios de búsqueda
- **Commit message:** `feat(search): implementa búsqueda recursiva funcional con casos base`

### 3. Verificación de propiedades y balance (70%)
- Implementar verificación de altura uniforme en hojas
- Crear validadores de cantidad mínima y máxima de claves por nodo
- Verificar propiedad de orden entre claves y subárboles
- **Commit message:** `feat(validation): implementa verificadores de propiedades B-tree`

---

## Sebastian Marquez Hoyos: Operaciones de Inserción Funcional (Commits 3, 4, 8)

### 1. Implementación de división de nodos (split) (30%)
- Desarrollar algoritmo funcional para dividir nodos llenos
- Manejar promoción de la clave mediana
- Pruebas unitarias para `t=2` y `t=3`
- **Commit message:** `feat(split): implementa lógica funcional de división de nodos`

### 2. Estrategia split-on-the-way-down (40%)
- Implementar inserción con división preventiva
- Manejar expansión de raíz cuando está llena
- Probar secuencias complejas de inserción
- **Commit message:** `feat(insert): implementa estrategia split-on-the-way-down para inserción`

### 3. Integración con datos reales (80%)
- Adaptar inserción con registros del dataset
- Manejar colisiones de claves generadas
- Optimizar rendimiento para grandes volúmenes
- **Commit message:** `integration: conecta inserción funcional con generador de claves`

---

## Persona 3: Transformación de Datos y Generación de Claves (Commits 5, 6, 9)

### 1. Carga y procesamiento del dataset (50%)
- Implementar lectura del dataset de Netflix (CSV)
- Crear estructura interna para almacenar registros
- Desarrollar sistema de filtrado y preprocesamiento
- **Commit message:** `feat(dataset): implementa carga y procesamiento del dataset de Netflix`

### 2. Generación de claves numéricas y textuales (60%)
- Implementar función de hashing para claves numéricas
- Crear algoritmo de checksum modular para claves textuales
- Pruebas para unicidad y distribución
- **Commit message:** `feat(keys): implementa generadores de claves numéricas y textuales`

### 3. Análisis de distribución de claves (90%)
- Implementar métricas de evaluación de distribución
- Crear visualizaciones básicas (histogramas)
- Documentar comparación entre estrategias de generación
- **Commit message:** `analysis: agrega análisis de distribución y calidad de claves generadas`

Planned features: 8
Features completed: 5

Progress indicator: 62%

---

## Persona 4: Análisis Experimental, Visualización y Documentación (Commit 10)

### Análisis experimental y documentación final (100%)
- Medición de tiempos para inserción y búsqueda
- Gráficas de rendimiento (tiempo vs. tamaño de árbol)
- Diagrama UML completo
- Preparar presentación y documentación final
- **Commit message:** `docs(final): completa análisis experimental, UML y documentación final`

---

## Documento de Diseño y Pruebas (Tarea Colaborativa)

### 1. Diagrama UML
- Responsabilidad compartida (liderada por Persona 4)
- Incluir clases, interfaces y relaciones
- Documentar métodos clave y parámetros
- **Debe completarse antes del commit 7**

### 2. Diseño de Pruebas
- Casos de prueba para cada funcionalidad
- Plan de pruebas de estrés usando dataset completo
- Criterios de aceptación para cada operación
- **Debe completarse antes del commit 5**

---

###Indicador de progreso = 12/100 = 0% Completo