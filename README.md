# MisDocsSeguros

App Android gratuita para guardar tus documentos personales (DNI, pasaporte, carnet de conducir, nóminas, contratos) en un solo lugar, ordenados por categorías, protegidos con huella y cifrados en el propio móvil, y compartirlos de forma segura con una marca de agua opcional.

> **Estado (diciembre 2026):** sprint 16 en curso ([sprint](docs/sprints/sprint-16.md)), con el General Framework IA **v1.3.7**. El MVP funcional está hecho hasta el sprint 15: biblioteca con categorías propias, bloqueo y cifrado, importar desde galería y archivos, foto con recorte, escaneo propio de varias páginas a PDF, compartir con marca de agua y capa de seguridad, e icono de la app. Falta cerrar la publicación en Google Play (INI-6). El estado vivo está en [PROJECT_STATE.md](docs/context/PROJECT_STATE.md).

## Características del MVP

- Biblioteca de documentos con categorías predefinidas y propias: filtrar, buscar por nombre, editar, reordenar y eliminar.
- Importar desde la galería o los archivos, hacer una foto con recorte y convertir imágenes a PDF.
- Escáner propio (sin librerías externas): recorte con las 4 esquinas y varias páginas en un solo PDF.
- Compartir uno o varios documentos tal cual o con marca de agua: texto libre, fecha, tamaño, giro, color y opacidad, y una capa de seguridad opcional.
- Bloqueo con huella o credencial del dispositivo y cifrado local (archivos y base de datos). Nada sale del móvil: la app no tiene acceso a internet.
- Español e inglés.

## Stack

Kotlin · Jetpack Compose + Material 3 · Navigation 3 · Koin · Room con SQLCipher · DataStore · Android Keystore y cifrado AES-GCM de los archivos · Coil (solo imágenes locales) · `PdfDocument` y `PdfRenderer` de Android para el escáner, los PDF y la marca de agua (ADR-0009) · General Framework IA (arquitectura Onion, MVI-Lite).

## Requisitos

- Android Studio (versión estable más reciente) y JDK 21 (toolchain de Gradle).
- Desde terminal: `ANDROID_HOME` definido y un `JAVA_HOME` con JDK 17 o superior (solo arranca el wrapper; el daemon usa el JDK 21 del proyecto, ver abajo). Android Studio crea `local.properties` al sincronizar por primera vez.
- Dispositivo o emulador con Android 8.0 (API 26) o superior.

## Compilar y ejecutar

```bash
./gradlew assembleDebug          # compilar
./gradlew installDebug           # instalar en el dispositivo conectado
./gradlew testDebugUnitTest      # pruebas unitarias
./gradlew lintDebug              # análisis estático
./gradlew bundleRelease          # AAB firmado para Google Play (necesita la clave de subida)
```

### Publicación

`bundleRelease` firma con una clave de subida que **no** está en el repositorio: se lee de `local.properties` o de las variables de entorno `UPLOAD_STORE_FILE`, `UPLOAD_STORE_PASSWORD`, `UPLOAD_KEY_ALIAS` y `UPLOAD_KEY_PASSWORD`. Sin ellas el build falla con un mensaje claro; `-PskipSigning` genera un AAB sin firmar (lo usa la CI). Cómo crear la clave y subir el AAB: [guía de publicación](docs/store/guia-publicacion.md).

La [política de privacidad](https://tomasmvazquez.github.io/MisDocsSeguros/privacy.html) y los [términos de uso](https://tomasmvazquez.github.io/MisDocsSeguros/terms.html) se publican en GitHub Pages desde la carpeta [`site/`](site/).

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

La app está en inglés (`values/`, idioma por defecto) y español (`values-es/`) y sigue el idioma del móvil; con cualquier otro idioma se muestra en inglés. Todos los textos viven en `:core:ui` (`strings_<área>.xml`) y cada texto nuevo se añade a la vez en `values/` y `values-es/`; llega a la pantalla con `stringResource` o `UiText`, nunca escrito en Kotlin. `TranslationsPolicyTest` y `HardcodedTextPolicyTest` (en `:app`, dentro de `testDebugUnitTest`) fallan si falta una traducción o hay un texto escrito a mano. El APK solo incluye recursos en inglés y español (`localeFilters` en `app/build.gradle.kts`).

## Estructura

```
build-logic/                    Plugins de convención de Gradle
app/                            Raíz de composición (Koin) y navegación (Navigation 3)
core/domain                     Result, errores y dispatchers comunes (Kotlin puro)
core/data                       Llamadas locales seguras, DataStore, base de datos y almacenamiento de archivos
core/ui                         Sistema de diseño, UiText, textos e iconos comunes y accesibilidad
core/security                   Keystore, cifrado, desbloqueo biométrico y bloqueo de la app
feature/library/domain          Documentos, categorías, escaneo, PDF y marca de agua (casos de uso)
feature/library/data            Repositorios, Room y archivos cifrados de la biblioteca
feature/library/presentation    Pantallas: biblioteca, visor, escáner, compartir y ajustes
docs/                           Documentación del producto y del proceso
```

## Documentación

- [Visión de producto](docs/vision.md)
- [Roadmap](docs/roadmap.md) e [iniciativas](docs/iniciativas/)
- [Sistema de diseño](docs/design/design-system.md) y [flujos](docs/design/flujos.md)
- [Arquitectura](docs/architecture.md) y [decisiones (ADR)](docs/adr/)
- [Estado del proyecto](docs/context/PROJECT_STATE.md): módulos, specs completadas y deuda técnica
- [Historias](docs/historias/), [sprints](docs/sprints/), [specs](docs/specs/) y [pruebas](docs/pruebas/)

## Estabilidad

**Objetivo (OBJ-1):** al menos el 99,5 % de sesiones sin crashes, es decir, como mucho un 0,5 % con un crash.

**Dónde se mira:** Play Console → la app → *Supervisar y mejorar* → *Android vitals* → *Resumen*. El detalle de cada fallo está en *Fallos y ANR*. Los datos empiezan a llegar cuando la app se instala desde Google Play, desde la pista de prueba interna (INI-6). Llegan con unos días de retraso y solo cuando hay un mínimo de usuarios: con pocos testers el panel puede quedar vacío.

**Qué mide Google:** la *tasa de crashes percibida por el usuario*, que es el porcentaje de usuarios activos diarios que sufrieron al menos un crash con la app en primer plano. Google considera mal comportamiento a partir del 1,09 % (8 % en un solo modelo de móvil). Android vitals cuenta usuarios y no sesiones, así que su tasa se usa como aproximación de OBJ-1: el objetivo es mantenerla por debajo del 0,5 %. Más información en la [documentación de Android vitals](https://developer.android.com/google/play/vitals/crash).

**De dónde salen los datos:** de los usuarios que aceptan compartir datos de uso y diagnóstico con Google, y solo para instalaciones hechas desde Google Play. La app no envía nada: no tiene permiso de internet (ADR-0002) ni ningún SDK de analítica, de crash reporting o de publicidad. `ThirdPartySdkPolicyTest` (en `:app`, dentro de `testDebugUnitTest`) falla si alguien añade uno al catálogo de versiones o a un script de Gradle.

## Licencia

Copyright 2026 Tomas Vazquez

Distribuido bajo la [Licencia Apache 2.0](LICENSE).
