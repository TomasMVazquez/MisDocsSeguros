# MisDocsSeguros

App Android gratuita para guardar tus documentos personales (DNI, pasaporte, carnet de conducir, nóminas, contratos) en un solo lugar, ordenados por categorías, protegidos con huella y cifrados en el propio móvil, y compartirlos de forma segura con una marca de agua opcional.

> Estado: arquitectura aprobada (sprint 0 cerrado). Desarrollo del MVP pendiente de empezar.

## Características del MVP

- Biblioteca de documentos con categorías predefinidas y propias.
- Escanear con la cámara y convertir a PDF.
- Compartir una copia con marca de agua opcional (texto libre y fecha).
- Bloqueo con huella y cifrado local. Nada sale del móvil: la app no tiene acceso a internet.
- Español e inglés.

## Stack

Kotlin · Jetpack Compose + Material 3 · Navigation 3 · Koin · Room (cifrado con SQLCipher) · DataStore · Android Keystore · ML Kit Document Scanner · General Framework IA (arquitectura Onion, MVI-Lite).

## Requisitos

- Android Studio (versión estable más reciente) y JDK 21.
- Dispositivo o emulador con Android 8.0 (API 26) o superior y Google Play services (para el escáner).

## Compilar y ejecutar

```bash
./gradlew assembleDebug          # compilar
./gradlew installDebug           # instalar en el dispositivo conectado
./gradlew testDebugUnitTest      # pruebas unitarias
./gradlew lintDebug              # análisis estático
```

### Integración continua

En cada pull request y cada push a `develop` y `main`, GitHub Actions ([`ci.yml`](.github/workflows/ci.yml)) ejecuta las pruebas unitarias, el lint y la compilación debug. Para lanzar las mismas comprobaciones en local antes de abrir un PR:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Si falta el JDK 21, Gradle lo descarga solo (plugin `foojay-resolver-convention`).

## Estructura

```
app/                 Raíz de composición, navegación y tema
core/domain          Modelos y resultados comunes (Kotlin puro)
core/data            Base de datos cifrada, DataStore y archivos cifrados
core/security        Keystore, cifrado y desbloqueo biométrico
core/ui              Sistema de diseño y utilidades de accesibilidad
feature/lock         Bienvenida y bloqueo
feature/library      Biblioteca, categorías, importar y visor
feature/scanner      Escaneo a PDF
feature/share        Compartir con marca de agua
docs/                Documentación del producto y del proceso
```

## Documentación

- [Visión de producto](docs/vision.md)
- [Roadmap](docs/roadmap.md) e [iniciativas](docs/iniciativas/)
- [Sistema de diseño](docs/design/design-system.md) y [flujos](docs/design/flujos.md)
- [Arquitectura](docs/architecture.md) y [decisiones (ADR)](docs/adr/)

## Estabilidad

Objetivo: al menos el 99,5 % de sesiones sin crashes. Se mide en Android vitals (Play Console → Calidad → Android vitals), sin SDK de analítica de terceros.

## Licencia

Copyright 2026 Tomas Vazquez

Distribuido bajo la [Licencia Apache 2.0](LICENSE).
