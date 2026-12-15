# Sprint 05 · 2026-12-08 → 2026-12-14

- Estado: CERRADO el 2026-12-08 (PR #25 fusionado en `develop`, e9178a1). Planning confirmada por Toms: «ok a todo». Empieza el mismo día en que se cerró el sprint 4 (regla «no hay trabajo entre sprints»).
- Objetivo del sprint: el usuario puede guardar en la app una foto de la galería o un PDF o imagen de Archivos con nombre y categoría, verlo en la biblioteca y abrir las imágenes a pantalla completa con zoom.
- Capacidad: 4 h por semana (más horas extra si Toms las suma) · Compromiso propuesto: 9 puntos (HU-10 5, HU-11 2, HU-18 2)
- Velocidad de referencia: sprints 1 a 4 = 3, 8, 4 y 6 puntos (media 5,25). El compromiso está por encima de la media; si la semana se queda corta, HU-11 pasa al sprint 6.
- Rama del sprint: `sprint/05`, creada desde `develop` (0ae8988) el 2026-12-08.

## Historias comprometidas

| Historia | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- |
| HU-10 · Importar una foto de la galería | 5 | `HU-10-importar-foto-galeria` | Primero, sola: crea la base de datos, el almacén de archivos y la tarjeta | HECHA: PR #22; QA (a) 7/8 (TC-7 opcional sin probar) |
| HU-11 · Importar una imagen o un PDF desde Archivos | 2 | `HU-11-importar-desde-archivos` | En paralelo con HU-18, cuando HU-10 esté fusionada | HECHA: PR #24; QA (a) 5/7 en el móvil + 2 aceptados sin probar (TC-4, TC-5) |
| HU-18 · Ver una imagen a pantalla completa | 2 | `HU-18-visor-de-imagen` | En paralelo con HU-11, cuando HU-10 esté fusionada | HECHA: PR #23; QA (a) 4/6 en el móvil, TC-4 opcional sin probar, TC-5 (TalkBack) sin confirmar |
| **Total** | **9** | | | |

- Paralelo: HU-11 ∥ HU-18 (independientes: HU-11 toca el flujo de importar y HU-18 el visor nuevo) · En secuencia: HU-11 y HU-18 después de HU-10 (las dos usan su base de datos y su tarjeta).
- Flujo por historia (`AGENTS.md`, regla 1b, y `ORCHESTRATOR.md`): rama desde `sprint/05` → `spec.md` aprobado por Toms → slices con TDD → compilación local en verde (`./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`, Toms) → PR contra `sprint/05` → Reviewer → QA (a) en `docs/pruebas/HU-n.md` → fusión aprobada por Toms. HU-11 y HU-18 van en hilos separados, uno por historia.
- Zona YELLOW prevista en HU-10: añadir Room (y su procesador KSP) a `gradle/libs.versions.toml` y crear el primer `@Database`. Se pide la aprobación en el `spec.md`.
- Mockups: `docs/design/mockups/HU-10.html` (HU-10 y HU-11) y `docs/design/mockups/HU-18.html`, aprobados por Toms el 2026-12-08.

## Tablero (Trello «MisDocsSeguros»)

Planning confirmada: se crean las tarjetas de INI-3 en «Backlog», y las de HU-10, HU-11 y HU-18 encabezan «Listo (DOR)» en el orden de trabajo con el comentario «Sprint 5».

## Estado

2026-12-08: sprint 4 cerrado (PR #21). Historias de INI-3 escritas (`docs/historias/INI-3.md`, 10 historias, 25 puntos), mockups de las historias del sprint y planning propuesta.
2026-12-08: Toms aprueba todo («ok a todo»): historias, decisiones (cifrado en INI-2, HU-17 incluida, sin límite de tamaño), mockups y planning de 9 puntos. Rama `sprint/05` subida y tarjetas en Trello. Empieza HU-10.
2026-12-08: HU-10 en curso: `spec.md` en `docs/specs/HU-10-importar-galeria/`, a la espera de la aprobación de Toms (incluye módulos nuevos, Coil y la primera base Room).
2026-12-08: Toms aprueba el `spec.md` de HU-10 («apruebo»). Código por capas con TDD; compilación local en verde en b4ca8e5 y prueba en el móvil OK. PR #22 hacia `sprint/05`.
2026-12-08: revisión de HU-10 en contexto limpio: 1 bloqueante (archivos huérfanos si se cancela la importación) corregido con TDD, y mejoras aplicadas. QA (a) registrado; quedan casos PENDIENTE para la próxima prueba en el móvil.
2026-12-08: QA (a) de HU-10 aprobado en el móvil de Toms («todo ok») y PR #22 fusionado en `sprint/05` (Toms: «si»). Empiezan HU-11 y HU-18 en paralelo.
2026-12-08: Toms decide compilar y hacer las pruebas manuales todas juntas en `sprint/05`. HU-11: revisión sin bloqueantes, QA (a) automático y PR #24 fusionado en `sprint/05`.
2026-12-08: pruebas manuales conjuntas de Toms en `sprint/05`: HU-10, HU-11 y HU-18 OK («todo ok»). Un PDF guardado aún no se abre: es lo esperado hasta HU-19. PR #25 `sprint/05 → develop` abierto.

## Cierre

- Review (2026-12-08): hechas según el DOD HU-10 (PR #22), HU-18 (PR #23) y HU-11 (PR #24). Las tres tienen revisión en contexto limpio (HU-10 con 1 bloqueante corregido antes de QA), QA (a) registrado y pruebas manuales de Toms en `sprint/05`. Por decisión de Toms, HU-11 y HU-18 se compilaron y probaron juntas en `sprint/05`, no por rama. No terminado: nada. Pendientes menores: HU-10 TC-7 (móvil casi lleno), HU-11 TC-4 y TC-5 (aceptados sin probar), HU-18 TC-4 (opcional) y TC-5 (TalkBack), y la mejora M6 de HU-11 (cobertura de las clases de plataforma).
- Objetivo del sprint: cumplido (importar de la galería y de Archivos, biblioteca con tarjetas y visor de imágenes con zoom).
- Velocidad: 9 puntos, hechos el día de inicio · Horas reales: sin apuntar.

## QA del sprint (momento b)

Regresión ligera sobre `sprint/05` (e45179d), 2026-12-08:

| Comprobación | Resultado |
| --- | --- |
| Cada historia tiene su registro de QA (a) | PASA (HU-10 7/8, HU-11 5/7 + 2 aceptados sin probar, HU-18 4/6, en `docs/pruebas/`) |
| CI «Test, Lint & Assemble Debug» en el PR #25 (`sprint/05 → develop`) | PASA (`success` en e45179d, 21:19 UTC), con `koverVerify` (80 % en dominio y 70 % global), así que la mejora M6 de HU-11 no hace falta |
| Pruebas de política y de sprints anteriores (`ThemeTokens`, `HardcodedText`, `Translations`, `Accessibility`, `ThirdPartySdk`, `Manifest`, `KoinGraphVerification`) | PASA (en la misma CI) |
| La app compilada desde `sprint/05`: importar de la galería y de Archivos, tarjetas y visor de imágenes | PASA (Toms en su móvil, 2026-12-08: «todo ok») |

Defectos: ninguno (sin DEF-n). Pendientes conocidos: HU-10 TC-7, HU-18 TC-4 y TC-5 (opcionales o sin confirmar), y el visor de PDF, que llega con HU-19. Resultado: APROBADO el 2026-12-08.

## Retrospectiva

2026-12-08 con Toms.

- Bien: las historias en paralelo (HU-11 ∥ HU-18) funcionaron perfectamente. Cada una tuvo su hilo y su rama, y la segunda en fusionarse integró la primera sin problemas.
- Mejorar: hacer las pruebas manuales y la compilación local en cada rama es laborioso para Toms. Además, una vez probó un build sin la última historia fusionada (HU-18).
- Acciones:
  1. Las pruebas manuales y la compilación local se hacen juntas en `sprint/NN`, cuando todas las historias de la tanda ya están fusionadas. Por rama quedan la revisión y el QA (a) automático, con los casos manuales en PENDIENTE. La lista incluye el commit que Toms debe ver en `git log -1`. Excepción: los cambios de Gradle, del manifiesto o de Room siguen pidiendo la compilación local antes de fusionar. Regla añadida en `AGENTS.md` (1b), `ORCHESTRATOR.md` y `docs/dod.md` (hecho en el cierre).

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD (2026-12-08)
- [x] QA de cada historia registrado: `docs/pruebas/HU-10.md`, `HU-11.md` y `HU-18.md`
- [x] QA del sprint sobre sprint/05 (regresión ligera con CI en verde)
- [x] PR sprint/05 → develop aprobado y fusionado (PR #25, Toms: «te doy el ok»)
- [x] Retrospectiva registrada
- [x] Trello y PROJECT_STATE.md al día
