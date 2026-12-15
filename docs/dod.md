# Definition of Done

Una historia solo pasa a «Hecho» si cumple todo lo siguiente.

## DOD general

- [ ] Código revisado en el pull request por el Reviewer, sin bloqueantes
- [ ] Pruebas unitarias escritas antes del código (TDD `RED → GREEN → REFACTOR`) y pasando, con formato GIVEN-WHEN-THEN del framework: nombre `` `given …, when …, then …` `` (en `androidTest`, `given…_when…_then…`) y bloques `// Given`, `// When`, `// Then`
- [ ] Cobertura Kover en verde: ≥ 80 % en `:domain` y ≥ 70 % global (`./gradlew koverVerify`)
- [ ] Comentarios solo donde explican el porqué de código no autoexplicativo: antes de comentar, se reescribe el código hasta que se entienda solo, y el Reviewer marca cada comentario innecesario (retro del sprint 6)
- [ ] Cada API de Compose o androidx nueva en el proyecto contrastada con el código fuente de androidx antes de fusionar (retro del sprint 6)
- [ ] En la nube, cada módulo compilado por separado contra las clases de los módulos de los que depende, como Gradle (retro del sprint 7, DEF-2)
- [ ] Si la historia añade o cambia un registro de Koin o un constructor inyectado, el diff se revisa a mano: cada tipo tiene definición o es extra, y ningún tipo JDK/Android queda sin registrar (retro sprint 9, DEF-8)
- [ ] Antes de la revisión, el diff se revisa a mano por APIs posteriores a `minSdk` sin guarda (`readNBytes`, `java.nio.file`, etc.) y por tokens de tema (`dp`, `sp`, `Color(0x…)`) fuera de `designsystem` (retro sprint 9, DEF-6 y DEF-8)
- [ ] Si la historia cambia un formato de nombre o de ruta de archivo, los tests de todos los módulos que lo usan se actualizan en la misma historia (retro sprint 9, DEF-7)
- [ ] Cada `when`, lambda y rama editada de un Composable que la nube no compila se lee a mano antes de pedir la fusión: llaves, ramas, exhaustividad e imports (retro sprint 10, DEF-12)
- [ ] Si la historia añade una biblioteca con código nativo (JNI, SQLite, SQLCipher), se prueba en el móvil de Toms antes de fusionarla en `sprint/NN` (retro sprint 10, DEF-10 y DEF-13)
- [ ] El Reviewer en contexto limpio se ejecuta siempre antes de pedir la fusión, nunca después (retro sprint 10, HU-28)
- [ ] La spec no da por supuesto ningún comportamiento visible para el usuario: lo dudoso se preguntó a Toms antes de aprobarla (retro del sprint 7, DEF-3)
- [ ] Si la historia añade un patrón de interfaz (un botón, un aviso, un gesto), la spec lista las otras pantallas con el mismo tipo de control y se preguntó a Toms si también va allí (retro del sprint 8, DEF-4)
- [ ] Auditoría de reutilización (framework v1.3.6): antes de crear un `@Composable`, la spec revisa `core.ui.designsystem.components`, `feature/<nombre>/presentation/components/` y `screens/<pantalla>/components/`; un componente usado en 2 pantallas de la misma feature se promueve a `feature/<nombre>/presentation/components/`, y uno usado en 2 o más features, a `:core:ui`. Sin duplicados en la revisión (retro del sprint 9, adopción de v1.3.6)
- [ ] Textos e iconos solo en `:core:ui` (framework v1.3.7): ni `<string>`/`<plurals>`/`<string-array>` ni `res/drawable*/` en `feature/**`, `:core:data` o `:app` (salvo `mipmap`); en las features se importa `core.ui.R as CoreUiR`. La puerta 6 del Reviewer lo comprueba
- [ ] Integración continua en verde en el PR `sprint/NN → develop` (en los PR de historia la sustituyen las pruebas JVM y la compilación local conjunta en `sprint/NN`)
- [ ] Criterios de aceptación verificados
- [ ] Casos de QA registrados en `docs/pruebas/HU-n.md`, con un caso por criterio de aceptación y el resultado (QA momento a, antes de fusionar en `sprint/NN`)
- [ ] Compilación local en verde antes de abrir el PR: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`
- [ ] APK de depuración instalado y probado en un emulador o dispositivo
- [ ] Documentación técnica o de usuario actualizada, incluido el README si la historia cambia cómo se instala, se ejecuta o se usa la app
- [ ] Sin defectos críticos ni bloqueantes abiertos

## DOD adicional con el framework Android

- [ ] `spec.md` en estado `IMPLEMENTED` y `tasks.md` con todas las slices marcadas
- [ ] Auditoría de puertas del Reviewer del framework sin bloqueantes
- [ ] `./gradlew testDebugUnitTest` y el test `verify()` de Koin en verde
- [ ] `PROJECT_STATE.md` actualizado y ADR registrado si hubo una decisión de arquitectura
- [ ] El proyecto abre y sincroniza en Android Studio, y la app se ejecuta y se depura desde allí en un emulador o dispositivo (prueba manual del usuario)

## Cierre de sprint

Un sprint solo se fusiona en `develop` con el QA del sprint (momento b) registrado en `docs/sprints/sprint-NN.md` y su checklist de cierre completo (plantilla «Sprint» en `docs/prompts/plantillas.md`).
