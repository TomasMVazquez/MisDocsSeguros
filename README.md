# MisDocsSeguros

App Android gratuita para guardar tus documentos personales (DNI, pasaporte, carnet de conducir, nóminas, contratos) en un solo lugar, ordenados por categorías, protegidos con huella y cifrados en el propio móvil, y compartirlos de forma segura con una marca de agua opcional.

> **Estado (diciembre 2026):** sprint 1 cerrado; sprint 2 con el alcance completo. La base técnica (HU-1) está hecha y fusionada en `develop`: proyecto creado con el General Framework IA, módulos `core` y la app compilando, con QA 6/6. Todavía no hay funcionalidades para el usuario: la app muestra una pantalla de inicio provisional.
>
> **Sprint 2 (7–13 dic), alcance completo:** HU-3 Integración continua, HU-8 Ajustes de arquitectura, HU-9 JDK del daemon de Gradle y HU-5 Tema claro y oscuro ([sprint](docs/sprints/sprint-02.md)). Siguiente: planning del sprint 3 (HU-6, HU-2). El estado vivo está en [PROJECT_STATE.md](docs/context/PROJECT_STATE.md).

## Características del MVP

- Biblioteca de documentos con categorías predefinidas y propias.
- Escanear con la cámara y convertir a PDF.
- Compartir una copia con marca de agua opcional (texto libre y fecha).
- Bloqueo con huella y cifrado local. Nada sale del móvil: la app no tiene acceso a internet.
- Español e inglés.

## Stack

Kotlin · Jetpack Compose + Material 3 · Navigation 3 · Koin · Room (cifrado con SQLCipher) · DataStore · Android Keystore · ML Kit Document Scanner · General Framework IA (arquitectura Onion, MVI-Lite).

## Requisitos

- Android Studio (versión estable más reciente) y JDK 21 (toolchain de Gradle).
- Desde terminal: `ANDROID_HOME` definido y un `JAVA_HOME` con JDK 17 o superior (solo arranca el wrapper; el daemon usa el JDK 21 del proyecto, ver abajo). Android Studio crea `local.properties` al sincronizar por primera vez.
- Dispositivo o emulador con Android 8.0 (API 26) o superior y Google Play services (para el escáner).

## Compilar y ejecutar

```bash
./gradlew assembleDebug          # compilar
./gradlew installDebug           # instalar en el dispositivo conectado
./gradlew testDebugUnitTest      # pruebas unitarias
./gradlew lintDebug              # análisis estático
```

### Integración continua

En cada pull request hacia `develop` o `main` y en cada push a esas ramas, GitHub Actions ([`ci.yml`](.github/workflows/ci.yml)) ejecuta las pruebas unitarias, el lint y la compilación debug. Para lanzar las mismas comprobaciones en local antes de abrir un PR:

```bash
./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug
```

Si falta el JDK 21, Gradle lo descarga solo (plugin `foojay-resolver-convention`).

### JDK del daemon de Gradle

El proyecto fija el JDK con el que corre el daemon de Gradle (*Daemon JVM criteria*) en [`gradle/gradle-daemon-jvm.properties`](gradle/gradle-daemon-jvm.properties): JDK 21, con URLs de descarga para cada sistema. Así Android Studio, la terminal y la CI usan el mismo JDK y comparten daemon (evita los errores de caché de Kotlin por daemons con JDK distintos). Si la máquina no tiene un JDK 21, Gradle lo descarga.

- **Android Studio**: en *Settings → Build, Execution, Deployment → Build Tools → Gradle*, «Gradle JDK» debe ser *Daemon JVM criteria*.
- **Cambiar de versión**: no edites el archivo a mano. Ejecuta `./gradlew updateDaemonJvm --jvm-version=<N>`, comprueba el build y versiona el archivo generado.
- **Comprobar**: `./gradlew --status` debe mostrar un solo daemon activo tras sincronizar el IDE y compilar desde la terminal.

### Idiomas

La app está en inglés (`values/strings.xml`, idioma por defecto) y español (`values-es/strings.xml`) y sigue el idioma del móvil; con cualquier otro idioma se muestra en inglés. Cada texto nuevo se añade a la vez en los dos archivos de su módulo y llega a la pantalla con `stringResource` o `UiText`, nunca escrito en Kotlin. `TranslationsPolicyTest` y `HardcodedTextPolicyTest` (en `:app`, dentro de `testDebugUnitTest`) fallan si falta una traducción o hay un texto escrito a mano. El APK solo incluye recursos en inglés y español (`localeFilters` en `app/build.gradle.kts`).

## Estructura

Módulos que ya existen:

```
build-logic/         Plugins de convención de Gradle
app/                 Raíz de composición (Koin) y navegación (Navigation 3)
core/domain          Result, errores y dispatchers comunes (Kotlin puro)
core/data            Llamadas locales seguras, DataStore y almacenamiento de archivos
core/ui              Sistema de diseño (tema, estado vacío), UiText, textos comunes y accesibilidad
core/security        Keystore, cifrado y desbloqueo biométrico (creado en HU-8; implementación en INI-2)
feature/library/presentation  Pantalla de inicio: biblioteca vacía (HU-2); domain y data llegan en INI-3
docs/                Documentación del producto y del proceso
```

Módulos planificados:

```
feature/lock         Bienvenida y bloqueo
feature/library      Biblioteca (domain, data), categorías, importar y visor
feature/scanner      Escaneo a PDF
feature/share        Compartir con marca de agua
```

## Documentación

- [Visión de producto](docs/vision.md)
- [Roadmap](docs/roadmap.md) e [iniciativas](docs/iniciativas/)
- [Sistema de diseño](docs/design/design-system.md) y [flujos](docs/design/flujos.md)
- [Arquitectura](docs/architecture.md) y [decisiones (ADR)](docs/adr/)
- [Estado del proyecto](docs/context/PROJECT_STATE.md): módulos, specs completadas y deuda técnica
- [Historias](docs/historias/), [sprints](docs/sprints/), [specs](docs/specs/) y [pruebas](docs/pruebas/)

## Estabilidad

Objetivo: al menos el 99,5 % de sesiones sin crashes. Se mide en Android vitals (Play Console → Calidad → Android vitals), sin SDK de analítica de terceros.

## Licencia

Copyright 2026 Tomas Vazquez

Distribuido bajo la [Licencia Apache 2.0](LICENSE).
