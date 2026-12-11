# Feature Spec: HU-27 · Cifrar la base de datos con SQLCipher

- **Status**: `APROBADA` (spec aprobada por Toms el 2026-12-11; implementada en `sprint/10`, PR 55 y DEF-10 a DEF-13)
- **Slug**: `HU-27-sqlcipher`
- **Historia**: HU-27 (épica EP-17, iniciativa INI-2) — `docs/historias/INI-2.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002, ADR-0003)
- **Target Modules**: `:core:security` (clave de la base de datos, envuelta por el Keystore), `:core:data` (apertura de Room con SQLCipher y migración), `:feature:library:data` (sin cambios de esquema previstos), `:app` (DI). Gradle: dependencia nueva.
- **Dependencia (YELLOW, aprobada por Toms el 2026-12-11)**: `net.zetetic:sqlcipher-android:4.21.0` (la versión más reciente publicada en Maven Central el 2026-12-11), con `androidx.sqlite` para el `SupportSQLiteOpenHelper` de Room.
- **Rama**: `HU-27-sqlcipher` (sale de `sprint/10`)
- **ADR**: ADR-0003 (Keystore; SQLCipher para la base de datos)
- **Skills**: `spec-driven-development`, `android-security`, `android-error-handling`, `android-testing`, `android-data-local`
- **Last Updated**: `2026-12-11`

---

## 1. Problema y objetivos

Los documentos están cifrados desde HU-26, pero su nombre, sus categorías y la lista de documentos siguen en claro en `LibraryDatabase` (Room). Quien lea el archivo de la base de datos ve esos datos. Esta historia cifra la base de datos con SQLCipher y guarda su clave envuelta por el Keystore, la misma clave maestra que usa HU-26.

## 2. Criterios de aceptación (de HU-27)

- Dado que la app arranca, cuando abre Room, entonces la base de datos usa SQLCipher con una clave guardada cifrada por el Keystore.
- Dado que la base de datos ya existe sin cifrar, cuando se actualiza la app, entonces se migra a cifrada sin perder datos.
- Dado que miro el archivo de la base de datos fuera de la app, cuando lo abro, entonces no se lee.

## 3. Decisiones de la spec

- **Clave**: una clave aleatoria de 256 bits, creada una vez. Se guarda envuelta con la clave maestra del Keystore (`EncryptionKeyProvider`, HU-26) en un archivo dentro de `noBackupFilesDir`. Nunca se escribe en claro.
- **Apertura**: `SupportOpenHelperFactory` de SQLCipher pasado al builder de Room. La clave se pide al `:core:security` en cada apertura.
- **Migración al primer arranque tras actualizar** (mismo criterio que HU-26):
  1. Si el archivo de la base de datos existe y no está cifrado (cabecera `SQLite format 3`), se crea una copia cifrada con `ATTACH` + `sqlcipher_export`.
  2. Se comprueba que el número de filas de cada tabla coincide.
  3. Solo entonces se reemplaza el archivo original y se borra la copia en claro (`-wal` y `-shm` incluidos).
  4. Si falla o se queda sin espacio, la base en claro queda intacta y se reintenta en el siguiente arranque. Mientras tanto, la app muestra el mismo progreso y aviso de HU-26.
- **Esquema de Room**: sin cambios previstos (la versión 3 de HU-26 se mantiene). Si el build local de Toms detecta una diferencia en el esquema JSON, se resuelve con una migración de Room y se pide aprobación antes de subirla.
- **Clave perdida**: si el Keystore pierde la clave maestra (por ejemplo al restablecer el móvil), la base de datos no se puede abrir. Es el mismo efecto que en HU-26 y lo explica el aviso de HU-28.
- **Copia de seguridad**: sin cambios (`allowBackup="false"`, HU-8 y HU-25).

## 4. Otras pantallas con el mismo control

No hay control visible nuevo. No aplica.

## 5. Arquitectura y cambios

- `:core:security`: `DatabaseKeyProvider` (genera, envuelve y devuelve la clave de la base de datos) y su prueba con un almacén de claves falso.
- `:core:data`: `DatabaseCipherMigration` (copia cifrada, verificación y reemplazo) detrás de una interfaz `EncryptedDatabaseStore` para poder probarla en la nube con un fake.
- `:feature:library:data`: `LibraryDatabase.build` recibe el `SupportOpenHelperFactory`. Sin cambios en DAOs ni entidades.
- `:app`: DI del `DatabaseKeyProvider` y de la migración; la migración se ejecuta junto a `EncryptionMigrationGate`, antes de abrir la biblioteca.

## 6. Pruebas

- RED → GREEN en la nube (JUnit puro, sin Android): `DatabaseKeyProviderTest` (la clave se crea una vez y se reutiliza; no se guarda en claro), `DatabaseCipherMigrationTest` (copia, verificación de filas, reemplazo; fallo a mitad deja la base original; sin espacio no empieza).
- Compilación local de Toms (obligatoria antes del merge por la dependencia y el posible cambio de Room): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.
- Manual (QA a, con su build): biblioteca con 10 documentos y 3 categorías creadas antes de actualizar. Tras actualizar, los 10 documentos y las 3 categorías aparecen; el archivo de la base de datos no se lee con un visor de SQLite.
- Comprobación del tamaño del APK y de la compatibilidad con páginas de 16 KB en el build local (la librería trae código nativo).

## 7. Fuera de alcance

- Cambiar la clave de la base de datos o rotarla.
- Copia de seguridad en la nube (próximamente, fuera del MVP).
- Cifrar el archivo de la copia de seguridad de la base de datos fuera de la app (no existe).
