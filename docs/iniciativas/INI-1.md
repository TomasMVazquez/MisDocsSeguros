# INI-1: Base técnica y estabilidad
- Objetivo al que contribuye: OBJ-1 (≥ 99,5 % de sesiones sin crashes)
- Problema u oportunidad: sin una base sólida y medición de estabilidad no se puede cumplir ni comprobar OBJ-1.
- Resultado esperado: proyecto Android creado con el General Framework IA (bootstrap), pruebas automáticas en CI y tasa de crashes visible en Android vitals de la Play Console (sin SDK de terceros que envíe datos, coherente con "solo local").
- Alcance: bootstrap del framework (primer sprint, después del sprint 0 de arquitectura), repositorio, CI, implementación del sistema de diseño aprobado (docs/design/design-system.md), pantalla de inicio vacía e internacionalización desde el inicio: todos los textos en recursos, en español e inglés.
- Fuera de alcance: analítica de uso de terceros.
- Priorización: habilitador (va primero), esfuerzo 2 semanas.
- Épicas: EP-1 Bootstrap del proyecto · EP-2 CI y calidad · EP-3 Sistema de diseño base e idiomas (implementación)
- Dependencias y riesgos: sistema de diseño aprobado (Diseñador), arquitectura, ADR y README aprobados (Arquitecto, sprint 0) y decisión de crear o no el repositorio remoto (la pregunta el Desarrollador).
- DOR: [x] objetivo [x] alcance [x] prioridad [x] riesgos [x] épicas
