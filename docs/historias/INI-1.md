# Historias de INI-1: Base técnica y estabilidad

- Iniciativa: docs/iniciativas/INI-1.md
- Estado: LISTAS (DOR cumplido) — en Trello: https://trello.com/b/O61iJlFP/misdocsseguros
- Estimación total: 19 puntos (HU-1 3 + HU-8 2 + HU-2 2 + HU-3 3 + HU-4 1 + HU-9 1 + HU-5 2 + HU-6 2 + HU-7 2)

## EP-1 · Bootstrap del proyecto

### HU-1: Crear el proyecto con el General Framework IA (épica EP-1)
Como desarrollador, quiero crear el proyecto MisDocsSeguros con el bootstrap del General Framework IA, para que todas las historias se construyan sobre la misma base.
Criterios de aceptación:
- Dado un proyecto Android vacío en GitHub\MisDocsSeguros, cuando se ejecuta el prompt de bootstrap del framework, entonces existen los módulos del núcleo y :app y el proyecto compila.
- Dado el proyecto creado, cuando se ejecutan las pruebas unitarias, entonces todas pasan.
- Dado el repositorio, cuando se revisa .gitignore, entonces no se versionan secretos, keystores ni local.properties.
- Dado el proyecto creado, cuando lo abro con Android Studio, entonces sincroniza sin errores ni pasos extra y puedo ejecutar y depurar la configuración «app» en un emulador o dispositivo.
- Dado el proyecto creado, cuando se revisa, entonces el applicationId y el namespace son com.applications.toms.misdocsseguros.
- Dado que el bootstrap propone versiones de librerías (zona YELLOW), cuando aún no hay aprobación, entonces no se modifica ningún archivo de Gradle.
Estimación: 3 puntos · Diseño: no aplica · Datos de prueba: no aplica
Nota: dividida el 2026-12-05 para que quepa en un sprint de 1 semana (4 puntos); los ajustes de arquitectura pasan a HU-8.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-8: Aplicar los ajustes de arquitectura al proyecto (épica EP-1)
Como desarrollador, quiero adaptar el proyecto creado a las decisiones del sprint 0, para que la app cumpla desde el principio la privacidad y la seguridad aprobadas.
Criterios de aceptación:
- Dado el proyecto, cuando se revisan dependencias y código, entonces no hay Retrofit, OkHttp, WorkManager ni tabla Outbox, y el manifiesto no declara el permiso INTERNET (ADR-0002).
- Dado el proyecto, cuando se revisan los módulos, entonces existe :core:security y las dependencias entre módulos coinciden con el diagrama D1 de docs/architecture.md (ADR-0003).
- Dado el manifiesto, cuando se revisa, entonces allowBackup es false y las reglas de extracción de datos excluyen todo (ADR-0007).
- Dado el proyecto ajustado, cuando se compila y se ejecutan las pruebas, entonces todo pasa.
Estimación: 2 puntos · Diseño: no aplica · Datos de prueba: no aplica
Dependencias: HU-1.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-2: Pantalla de inicio (épica EP-1)
Como usuario, quiero ver una pantalla de inicio al abrir la app, para saber que estoy en MisDocsSeguros.
Criterios de aceptación:
- Dado que la app está instalada, cuando la abro, entonces veo la pantalla de inicio con el nombre MisDocsSeguros y el estado vacío del diseño aprobado ("Aún no tienes documentos").
- Dado que giro el móvil o cambio a modo oscuro, cuando vuelvo a la pantalla, entonces no se pierde el estado ni hay errores.
Estimación: 2 puntos · Diseño: docs/design/preview.html (pantalla «Biblioteca vacía»), aprobado · Datos de prueba: no aplica
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

## EP-2 · CI y calidad

### HU-3: Integración continua (épica EP-2)
Como desarrollador, quiero que las pruebas y el análisis estático se ejecuten automáticamente en cada pull request, para no fusionar código roto.
Criterios de aceptación:
- Dado un pull request en GitHub, cuando se abre o se actualiza, entonces GitHub Actions compila, ejecuta las pruebas unitarias y el lint.
- Dado que alguna comprobación falla, cuando intento fusionar, entonces la fusión queda bloqueada.
- Dado que se decide trabajar sin repositorio remoto, cuando se cierra la historia, entonces existe un comando local documentado en el README que ejecuta las mismas comprobaciones.
Estimación: 3 puntos · Diseño: no aplica · Datos de prueba: no aplica
Dependencias: decisión sobre el repositorio remoto (fase 3).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-4: Medir la estabilidad sin enviar datos a terceros (épica EP-2)
Como dueño del producto, quiero medir la tasa de sesiones sin crashes sin añadir SDK de terceros, para cumplir OBJ-1 respetando que los datos no salen del móvil.
Criterios de aceptación:
- Dado el proyecto, cuando se revisan las dependencias, entonces no hay SDK de analítica, crash reporting ni publicidad.
- Dado que la app está subida a la pista de prueba interna, cuando consulto Android vitals en la Play Console, entonces veo la tasa de crashes.
- Dado el README, cuando lo leo, entonces explica dónde consultar la tasa y que el objetivo es ≥ 99,5 % de sesiones sin crashes.
Estimación: 1 punto · Diseño: no aplica · Datos de prueba: no aplica
Dependencias: el segundo criterio se verifica tras la primera subida a prueba interna (INI-6).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-9: JDK del daemon de Gradle definido en el proyecto (épica EP-2)
Como desarrollador, quiero que el proyecto fije el JDK con el que corre el daemon de Gradle (Daemon JVM criteria), para que Android Studio, la terminal y la CI usen el mismo JDK 21 y no haya daemons compitiendo.
Criterios de aceptación:
- Dado el repositorio, cuando se revisa, entonces existe gradle/gradle-daemon-jvm.properties generado con ./gradlew updateDaemonJvm, pide JDK 21 e incluye las URLs de descarga (vía foojay-resolver, HU-3), y está versionado.
- Dado el proyecto abierto en Android Studio, cuando sincroniza, entonces el JDK de Gradle es el definido por el proyecto (Daemon JVM criteria) y el IDE ya no recomienda migrar.
- Dado Windows con Android Studio y la terminal abiertos, cuando ejecuto ./gradlew y sincronizo el IDE, entonces ambos reutilizan el mismo daemon y no aparecen errores de caché de Kotlin por daemons con JDK distintos.
- Dada una máquina o la CI sin JDK 21 instalado, cuando ejecuto ./gradlew, entonces Gradle descarga el JDK 21 y la compilación, las pruebas y el lint pasan (check «Test, Lint & Assemble Debug» en verde).
- Dado el README, cuando lo leo, entonces explica cómo actualizar el JDK del daemon con ./gradlew updateDaemonJvm.
Estimación: 1 punto · Diseño: no aplica · Datos de prueba: no aplica
Dependencias: HU-3. Toca archivos raíz de Gradle (zona YELLOW): requiere aprobación antes de implementar.
Nota: añadida el 2026-12-07 a pedido de Toms, porque Android Studio recomienda migrar y apareció un problema de caché de Kotlin en Windows por daemons compitiendo.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

## EP-3 · Sistema de diseño base e idiomas

### HU-5: Tema visual claro y oscuro (épica EP-3)
Como usuario, quiero que la app respete el modo claro u oscuro de mi móvil, para leer cómodamente en cualquier momento.
Criterios de aceptación:
- Dado el móvil en modo claro, cuando abro la app, entonces se muestra el tema claro; y en modo oscuro, el tema oscuro.
- Dado el código, cuando se revisan las pantallas, entonces no hay colores ni tamaños escritos a mano: todo sale del tema.
Estimación: 2 puntos · Diseño: docs/design/design-system.md, aprobado · Datos de prueba: no aplica
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-6: App en español e inglés (épica EP-3)
Como usuario, quiero la app en el idioma de mi móvil, para entender todos los textos.
Criterios de aceptación:
- Dado el móvil en español, cuando abro la app, entonces todos los textos aparecen en español.
- Dado el móvil en inglés, cuando abro la app, entonces todos los textos aparecen en inglés.
- Dado el móvil en otro idioma, cuando abro la app, entonces se muestra en inglés, el idioma por defecto (decisión de Toms, 2026-12-05).
- Dado el código, cuando se revisan las pantallas, entonces no hay textos escritos a mano: todos están en recursos.
Estimación: 2 puntos · Diseño: no aplica · Datos de prueba: móvil configurado en español, inglés y un tercer idioma
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-7: Accesibilidad base (épica EP-3)
Como usuario con letra grande o lector de pantalla, quiero poder usar la app sin que se corten los textos, para no depender de nadie.
Criterios de aceptación:
- Dado el tamaño de letra del sistema al 150 %, cuando abro cualquier pantalla, entonces ningún texto se corta ni se superpone.
- Dado TalkBack activado, cuando recorro la pantalla de inicio, entonces todos los elementos se anuncian con una descripción comprensible.
- Dado cualquier botón, cuando se mide, entonces su zona táctil es de al menos 48 dp.
Estimación: 2 puntos · Diseño: no aplica · Datos de prueba: tamaños de letra 100 %, 150 % y 200 %
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

## Dudas abiertas

Ninguna. Diseño y arquitectura aprobados: las 9 historias cumplen el DOR y están en el tablero de Trello «MisDocsSeguros» (columna «Listo (DOR)»).
