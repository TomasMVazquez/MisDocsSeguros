# Feature Spec: HU-9 · JDK del daemon de Gradle definido en el proyecto

- **Status**: `IMPLEMENTED` (aprobado por Toms el 2026-12-07)
- **Slug**: `HU-9-daemon-jvm`
- **Target Modules**: ninguno de producción. Toca `gradle/gradle-daemon-jvm.properties` (nuevo), `README.md`
- **Last Updated**: `2026-12-07`

---

## 1. Problem Statement & Goals

Hoy el daemon de Gradle corre con el JDK que encuentre cada herramienta: Android Studio usa su «Gradle JDK» (normalmente el JBR embebido) y la terminal usa `JAVA_HOME`. Con JDK distintos, Gradle no puede reutilizar el daemon: se levantan dos, compiten por la caché de Kotlin en `build/` y en Windows aparecen errores de caché bloqueada o corrupta. Además, Android Studio recomienda migrar a *Daemon JVM criteria*.

Con *Daemon JVM criteria* (Gradle 8.13+, estable en Gradle 9) el proyecto declara en `gradle/gradle-daemon-jvm.properties` qué JDK necesita el daemon. El wrapper, el IDE y la CI eligen (o descargan) ese mismo JDK, así que todos comparten daemon.

### Acceptance Criteria (de `docs/historias/INI-1.md`)
- [ ] Existe `gradle/gradle-daemon-jvm.properties` generado con `./gradlew updateDaemonJvm`, pide JDK 21, incluye las URLs de descarga (vía foojay, HU-3) y está versionado.
- [ ] Al sincronizar en Android Studio, el JDK de Gradle es el definido por el proyecto (*Daemon JVM criteria*) y el IDE ya no recomienda migrar.
- [ ] En Windows, con Android Studio y la terminal abiertos, `./gradlew` y la sincronización reutilizan el mismo daemon y no hay errores de caché de Kotlin.
- [ ] En una máquina o CI sin JDK 21, `./gradlew` descarga el JDK 21 y compilación, pruebas y lint pasan (check «Test, Lint & Assemble Debug» en verde).
- [ ] El README explica cómo actualizar el JDK del daemon con `./gradlew updateDaemonJvm`.

### Explicit Non-Goals (YAGNI)
- Cambiar la versión de Gradle, AGP, Kotlin o el `jvmToolchain(21)` de `build-logic` (el toolchain de compilación ya es 21; esto solo fija el JDK del *daemon*).
- Fijar un proveedor de JDK (`toolchainVendor`): cualquier JDK 21 vale, así se reutiliza el Temurin 21 que instala la CI y el que ya tenga Toms.
- Cambiar `ci.yml`: `setup-java` ya instala Temurin 21, que cumple el criterio.
- Versionar ajustes del IDE (`.idea/` sigue ignorado).

---

## 2. YELLOW-Zone Approvals Required

- [x] Archivo raíz de Gradle nuevo: `gradle/gradle-daemon-jvm.properties` (generado, no escrito a mano).
- Dependencias en `gradle/libs.versions.toml`: `None`. Plugins / `build-logic`: `None` (el plugin `foojay-resolver-convention` 1.0.0 ya está desde HU-3).
- Room, manifiesto, módulos, CI: `None`.

---

## 3. Diseño

### Generación del archivo
En el equipo de Toms (las sesiones en la nube no pueden ejecutar Gradle: falta el Android SDK y `dl.google.com` está bloqueado):

```
./gradlew updateDaemonJvm --jvm-version=21
```

Gradle consulta foojay (gracias a `foojay-resolver-convention`) y escribe `gradle/gradle-daemon-jvm.properties` con:
- `toolchainVersion=21`
- `toolchainUrl.<SO>.<ARQ>=https://api.foojay.io/...` para cada plataforma (Linux, macOS, Windows; x86-64 y AArch64), que usa el wrapper para descargar el JDK si falta.

Se versiona tal cual. No se edita a mano.

### Android Studio
Tras sincronizar, en *Settings → Build, Execution, Deployment → Build Tools → Gradle*, «Gradle JDK» debe mostrar *Daemon JVM criteria* (o aceptar la sugerencia de migrar). Es un ajuste local de `.idea/`, por eso se documenta en el README y no se versiona.

### README
En la sección de requisitos/comandos se añade:
- Que el JDK del daemon lo fija `gradle/gradle-daemon-jvm.properties` (JDK 21) y Gradle lo descarga si falta.
- Cómo actualizarlo: `./gradlew updateDaemonJvm --jvm-version=<N>` y versionar el archivo resultante.
- Cómo comprobarlo en Android Studio (Gradle JDK = *Daemon JVM criteria*).
- Se ajusta la línea «`JAVA_HOME` con JDK 17 o superior»: `JAVA_HOME` solo arranca el wrapper; el daemon usa el JDK 21 del proyecto.

---

## 4. Verificación

Los PR de historia hacia `sprint/02` no ejecutan CI, así que se valida en local.

| Comprobación | Dónde |
| --- | --- |
| `./gradlew updateDaemonJvm --jvm-version=21` genera el archivo con `toolchainVersion=21` y URLs | Equipo de Toms |
| `./gradlew --stop` y luego `./gradlew testDebugUnitTest lintDebug assembleDebug` pasa | Equipo de Toms |
| Android Studio sincroniza sin recomendar migrar; Gradle JDK = *Daemon JVM criteria* | Equipo de Toms |
| `./gradlew --status` tras sincronizar el IDE y ejecutar en terminal muestra un solo daemon activo | Equipo de Toms (Windows) |
| Check «Test, Lint & Assemble Debug» en verde | PR `sprint/02 → develop` |
