# Roadmap: MisDocsSeguros

- Entrada: docs/vision.md (GO, 2026-12-05)
- Método de priorización: RICE = Alcance × Impacto × Confianza ÷ Esfuerzo
- Estado: APROBADO — prioridades aprobadas por Toms el 2026-12-05

## Escalas usadas

- Alcance (R): % de usuarios activos que usarán la iniciativa cada mes (0–100).
- Impacto (I): 3 = enorme, 2 = alto, 1 = medio, 0,5 = bajo, 0,25 = mínimo.
- Confianza (C): 100 % = datos claros, 80 % = buena intuición, 50 % = suposición.
- Esfuerzo (E): semanas de trabajo de una persona, estimación gruesa. No incluye el tiempo del Diseñador ni del sprint 0 de arquitectura, que son comunes a todas las iniciativas.
- Habilitador: iniciativa necesaria para que las demás existan o se publiquen; no compite en RICE y va primero.

## Puntuación RICE

| ID | Iniciativa | Objetivo | R | I | C | E | RICE | Tipo |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| INI-1 | Base técnica y estabilidad | OBJ-1 | — | — | — | 2 | — | Habilitador |
| INI-3 | Biblioteca de documentos | OBJ-2 | 100 | 3 | 90 % | 3 | 90 | Funcional |
| INI-2 | Bloqueo con huella o PIN y cifrado | OBJ-1, OBJ-2 | 100 | 2 | 80 % | 2 | 80 | Funcional |
| INI-4 | Escanear a PDF | OBJ-2 | 70 | 2 | 80 % | 2 | 56 | Funcional |
| INI-7 | Alcance y marketing en la Play Store (ASO) | OBJ-3 | 100 | 1 | 50 % | 1 | 50 | Crecimiento |
| INI-5 | Compartir con marca de agua | OBJ-2 | 50 | 3 | 60 % | 2 | 45 | Funcional |
| INI-8 | Copia de seguridad en la nube | OBJ-2 | 40 | 1 | 50 % | 4 | 5 | Fase 2 |
| INI-6 | Publicación en la Play Store | OBJ-2 | — | — | — | 1 | — | Habilitador |

## Roadmap

| Horizonte | Iniciativas (orden de ejecución) | Motivo |
| --- | --- | --- |
| Antes del MVP | Diseñador (identidad, sistema de diseño y flujos) → Arquitecto (sprint 0: arquitectura, ADR y README) | Pasos del proceso, no iniciativas: dan las bases que necesitan todas las historias |
| Ahora (MVP) | INI-1 → INI-3 → INI-2 → INI-4 → INI-5 → INI-6 | Alcance del MVP aprobado en la visión; la biblioteca va antes porque el bloqueo, el escaneo y la marca de agua actúan sobre los documentos guardados |
| Siguiente | INI-7 | Empieza tras publicar, para perseguir las 50–100 descargas y fijar la métrica de OBJ-3 |
| Después | INI-8, nuevos idiomas | Fuera del MVP por decisión de negocio (almacenamiento solo local y español e inglés en la primera versión) |

**Punto de control tras el sprint 16 (Toms, 2026-12-15):** antes de empezar la fase 2 (INI-7 e INI-8) hay una reunión con negocio y POs para validar cómo fueron las pruebas del MVP y decidir qué arreglar o cambiar. No hay historias planificadas antes de esa reunión.

Nota: el bloqueo con cifrado (INI-2) depende de que exista la biblioteca (INI-3); por eso se ejecuta justo después.

## Decisiones tomadas (2026-12-05)

- Los documentos se guardan cifrados en el dispositivo, además del bloqueo de la app (INI-2).
- Organización: categorías predefinidas (Identidad, Trabajo, Vehículo, Salud, Otros) y el usuario puede crear las suyas (INI-3).
- Marca de agua opcional al compartir: si se añade, el usuario escribe el texto y una casilla permite incluir la fecha (INI-5).
- Idiomas: el MVP sale en español e inglés (INI-1 y INI-6); más idiomas en la segunda fase.

Sin preguntas abiertas: todas las iniciativas del MVP cumplen el DOR.
