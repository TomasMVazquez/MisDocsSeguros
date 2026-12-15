# Plantillas de salida de los agentes

Copia cada plantilla al empezar un proyecto; son también el formato de salida que debe respetar cada agente.

**Visión de producto (fase 1)**

```markdown
# Visión de producto: <nombre>
- Nombre: <nombre> · verificado en la tienda de apps el <fecha>
- Problema: <qué duele y a quién>
- Cliente objetivo: <perfil y contexto>
- Alternativas actuales: <qué usan hoy>
- Propuesta de valor: <por qué nos elegirán>
- Modelo de negocio: <cómo genera ingresos, ahorro o alcance (por ejemplo, app gratuita sin monetización)>
- Objetivos: OBJ-1 <métrica: actual → objetivo, fecha> (en apps gratuitas, por defecto: sesiones sin crashes, descargas e instalaciones activas)
- Métrica principal (north star): <una>
- Hipótesis críticas: <hipótesis + cómo validarla>
- Alcance del MVP: <incluye> / Fuera de alcance: <excluye>
- Decisión: go / no-go, fecha y quién aprueba
```

**Iniciativa (fase 2)**

```markdown
# INI-<n>: <nombre>
- Objetivo al que contribuye: OBJ-<n>
- Problema u oportunidad: <descripción>
- Resultado esperado: <métrica y valor objetivo>
- Alcance / Fuera de alcance: <...>
- Priorización: <RICE o WSJF con puntuación>
- Épicas: EP-<n> <nombre>
- Dependencias y riesgos: <...>
- DOR: [ ] objetivo [ ] alcance [ ] prioridad [ ] riesgos [ ] épicas
```

**Historia de usuario (fase 2)**

```markdown
# HU-<n>: <título> (épica EP-<n>)
Como <rol>, quiero <acción>, para <beneficio>.
Criterios de aceptación:
- Dado <contexto>, cuando <acción>, entonces <resultado>
- Dado <contexto de error>, cuando <acción>, entonces <resultado>
Estimación: <puntos>  ·  Diseño: <enlace>  ·  Datos de prueba: <...>
DOR: [ ] redactada [ ] criterios [ ] estimada [ ] sin bloqueos [ ] diseño [ ] datos
```

**Caso de prueba (fase 4)**

```markdown
# TC-<n>: <título> (historia HU-<n>, criterio <n>)
Precondiciones: <...>
Pasos: 1. <...> 2. <...>
Resultado esperado: <...>
Resultado obtenido: <pasa / falla + defecto DEF-<n>>
```

**Informe de validación (fase 4)**

```markdown
# Validación INI-<n>
- Pruebas: <ejecutadas / pasan / fallan>; defectos abiertos por severidad
- UAT: <aprobada por, fecha>
- Métricas de negocio: <métrica: esperado vs real>
- Hipótesis: <confirmada / refutada>
- Decisión: perseverar / pivotar / parar, y cambios al backlog
```

**Arquitectura (sprint 0)**

```markdown
# Arquitectura: <nombre de la app>
- Requisitos no funcionales: <seguridad, privacidad, offline, rendimiento, idiomas, accesibilidad>
- Stack y framework técnico: <lenguaje, plataforma, framework>
- Patrón de presentación: <MVVM, MVI u otro> (ADR-<nnnn>)
- Diagramas (Mermaid): módulos y dependencias · flujo de datos por capas · secuencias de los flujos críticos
- Módulos y dependencias: <módulo: responsabilidad → de qué depende>
- Modelo de datos: <entidades principales y relaciones>
- Almacenamiento: <dónde y cómo se guarda cada dato>
- Seguridad: <cifrado, autenticación, permisos, datos que salen del dispositivo>
- Dependencias externas permitidas: <librería: motivo>
- Mapa iniciativas → módulos: INI-<n> → <módulos>
- Riesgos técnicos: <riesgo + mitigación>
- ADR: ADR-<nnnn> <título>
- Estado: BORRADOR / APROBADA, fecha y quién aprueba
```

**Sistema de diseño (fase 2)**

```markdown
# Sistema de diseño: <nombre de la app>
- Identidad: <logo o icono, tono visual, referencias>
- Paleta: <colores principales, secundarios, error; modo claro y oscuro>
- Tipografía: <familias y escala de tamaños>
- Espaciados y formas: <escala de espaciado, radios de esquina>
- Componentes base: <botones, campos, tarjetas, listas, diálogos>
- Accesibilidad: <contraste mínimo, texto al 150-200 %, zonas táctiles ≥ 48 dp>
- Flujos principales: <flujo: pantalla → pantalla>
- Estado: BORRADOR / APROBADO, fecha y quién aprueba
```

**Roadmap (fase 2)**

```markdown
# Roadmap: <nombre>
| Orden | Iniciativa | Objetivo (OBJ) | Valor | Esfuerzo | Estado |
| 1 | INI-<n> · <nombre> | OBJ-<n> | Alto/Medio/Bajo | S/M/L | Pendiente/En curso/Hecha |
Siguiente revisión: <fecha> · Aprobado por: <quién>, <fecha>
```

**Sprint (docs/sprints/sprint-NN.md, fase 3)**

```markdown
# Sprint <NN> · <fecha inicio> → <fecha fin>
- Objetivo del sprint: <una frase>
- Capacidad: <horas de revisión> · Compromiso: HU-<n> (<puntos>), HU-<m> (<puntos>)
- Paralelo: HU-<n> ∥ HU-<m> (independientes) · En secuencia: HU-<k> después de HU-<n> (<motivo>)
## Estado
<fecha>: <avance, bloqueos, siguiente puerta>
## Cierre
- Hecho según DOD: HU-<n> · No terminado: HU-<m> (motivo)
- Velocidad: <puntos> · Horas reales: <h>
## Retrospectiva
- Bien: <...> · Mejorar: <...> · Acciones: 1) <...>
## Checklist de cierre
- [ ] Review hecha con lo terminado según el DOD
- [ ] QA de cada historia registrado (docs/pruebas/HU-n.md)
- [ ] QA del sprint sobre sprint/NN (regresión ligera con CI en verde)
- [ ] PR sprint/NN → develop aprobado y fusionado
- [ ] Retrospectiva registrada
- [ ] Trello al día
- [ ] PROJECT_STATE.md al día: «Estado del proceso», registro de módulos, specs completadas y deuda técnica (sin entradas duplicadas ni pendientes ya hechos)
```

**Revisión (docs/specs/<slug>/review.md, fase 3)**

```markdown
# Revisión: PR #<n> · HU-<n>
- Veredicto: SIN BLOQUEANTES / CON BLOQUEANTES
- Puertas del framework: <puerta: OK / FALLA>
## Hallazgos
| Tipo (BLOQUEANTE / MEJORA) | Archivo:línea | Problema | Propuesta |
- Recomendación: pasar a QA / volver a «En curso»
```

**Defecto (fase 3 y 4)**

```markdown
# DEF-<n>: <título>
- Historia: HU-<n> · Caso: TC-<n> · Severidad: crítica/alta/media/baja
- Pasos para reproducir: 1) <...>
- Resultado esperado: <...> · Resultado obtenido: <...>
- Entorno: <dispositivo/emulador, versión de Android, versión de la app>
- Estado: abierto / corregido en DEF-<n>-<resumen> / verificado
```

**Plan de pruebas de iniciativa (fase 4)**

```markdown
# Plan de pruebas: INI-<n>
- Alcance: HU-<n>…HU-<m> · Fuera de alcance: <...>
- Tipos de prueba: integración, regresión, rendimiento, seguridad, accesibilidad
- Entornos: <emuladores y dispositivos, versiones de Android>
- Criterios de salida: 100 % de criterios probados, sin defectos críticos ni altos abiertos
- Resultado: <resumen> · UAT firmada por: <quién>, <fecha>
```

**ADR (docs/adr/NNNN-<slug>.md)**

```markdown
# ADR-<NNNN>: <decisión>
- Estado: propuesta / aceptada / sustituida por ADR-<n> · Fecha: <fecha>
- Contexto: <qué problema obliga a decidir>
- Decisión: <qué se decide>
- Alternativas descartadas: <opción y motivo>
- Consecuencias: <qué gana y qué cuesta>
```
