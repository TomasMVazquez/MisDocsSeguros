# ADR-0001: Base técnica con el General Framework IA
- Estado: Aceptado — arquitectura aprobada por Toms el 2026-12-05
- Contexto: el autor desarrolla apps Android y tiene un framework propio con reglas para agentes de IA.
- Opciones: (a) General Framework IA; (b) proyecto Android estándar sin reglas.
- Decisión: (a). Arquitectura Onion Core + Feature, MVI-Lite, Koin, Compose, Navigation 3, Room y DataStore, con el flujo de especificaciones del framework.
- Consecuencias: todas las historias siguen spec.md y tasks.md; los ajustes de esta app se registran en ADR-0002 y ADR-0003.
