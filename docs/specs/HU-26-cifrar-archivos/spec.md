# Feature Spec: HU-26 · Cifrar los archivos de los documentos

- **Status**: `PENDIENTE DE APROBACIÓN` (borrador del 2026-12-11)
- **Slug**: `HU-26-cifrar-archivos`
- **Historia**: HU-26 (épica EP-17, iniciativa INI-2) — `docs/historias/INI-2.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002, ADR-0003)
- **Target Modules**: `:core:security` (nuevo contenido: clave maestra y cifrado de archivos), `:core:data` (`FileStorage` cifrado), `:feature:library:data` (uso de `FileStorage`), `:app` (DI y migración al primer arranque).
- **Rama**: `HU-26-cifrar-archivos` (sale de `sprint/09`)
- **ADR**: ADR-0003 (Keystore + AES-256-GCM para archivos; SQLCipher en HU-27)
- **Skills**: `spec-driven-development`, `android-security`, `android-error-handling`, `android-testing`, `android-data-local`
- **Last Updated**: `2026-12-11` (nombres `.enc` confirmados por Toms)

---

## 1. Problema y objetivos

Los archivos de los documentos (imágenes y PDF) están en claro en `filesDir`. Si alguien los copia fuera de la app, los lee. HU-26 los cifra con una clave maestra del Android Keystore. La base de datos va en HU-27.

## 2. Criterios de aceptación (de HU-26)

- [ ] AC1: Un documento nuevo se guarda cifrado con AES-256-GCM y la clave maestra del Keystore.
- [ ] AC2: Al abrir un documento, la app lo descifra en memoria y lo muestra igual que hoy.
- [ ] AC3: Un archivo cifrado copiado fuera de la app no se puede leer.
- [ ] AC4: Los documentos ya guardados en claro se cifran solos al primer arranque tras la actualización, con progreso y de forma reanudable (opción A, decisión de Toms, 2026-12-11).

## 3. Decisiones de la spec

- **Clave**: una clave AES-256 en el Android Keystore, con alias fijo. Sin exportación. Si el Keystore la invalida (restablecimiento o cambio de bloqueo de pantalla), los archivos no se recuperan; el aviso va en HU-28 (ADR-0003).
- **Formato**: IV aleatorio de 12 bytes y etiqueta GCM de 16 bytes, delante del contenido, en el mismo archivo. Sin librería extra: `javax.crypto` (ADR-0003).
- **Escritura**: se escribe `<nombre>.enc.part`, se verifica (se descifra y compara el tamaño y un hash), se renombra a `<nombre>.enc` y solo entonces se borra el original en claro. Así un corte no pierde nada.
- **Lectura**: `FileStorage` descifra en memoria. Los visores (HU-18, HU-19) reciben bytes o un archivo temporal descifrado; el temporal se borra al cerrar el visor. Decisión: la lectura va por flujo, sin copia persistente.
- **Migración (AC4)**: `MigrateEncryptionUseCase` recorre los archivos sin `.enc`, los cifra uno a uno y guarda el progreso en DataStore (`:core:data`). No usa WorkManager (ADR-0002). Se ejecuta en un corrutina de `:app` al arrancar, con una pantalla de progreso bloqueante hasta terminar. Si se corta, arranca de nuevo desde el último archivo verificado.
- **Espacio**: antes de empezar se comprueba espacio libre ≥ tamaño total de la biblioteca. Si no hay, se para con un aviso «No hay espacio para cifrar tus documentos» y se reintenta en el siguiente arranque (confirmado por Toms, 2026-12-11).
- **Errores**: `DataError.Local` (ENOSPC, Keystore no disponible); se mapean a `UiText` (`:core:ui`).
- **Cancelación**: `CancellationException` se relanza, nunca se traga.

## 3b. Decisión de Toms (2026-12-11): descifrar al mostrar

Las miniaturas de la biblioteca, la vista previa de «Editar» y el visor de PDF leían el archivo en claro. Toms eligió «Descifrar al mostrar»:
- **Miniaturas y vista previa**: un `Fetcher` de Coil descifra los bytes en memoria al mostrarlas. Nada en claro en disco.
- **Visor de imagen y de PDF**: el archivo descifrado va a un temporal en la caché de la app, que se borra al cerrar el visor. `PdfRenderer` necesita un archivo seekable, así que el temporal es obligatorio para el PDF.
- **Escritura**: `FileStorage.copyFrom` y `write` cifran antes de escribir (`.part` → verificar → renombrar, como en §3).
- **Excepción aceptada (decisión de Toms, 2026-12-11, «Aceptar y documentar»)**: la miniatura de un PDF se muestra con `PdfPageDecoder`, que necesita un archivo seekable. Coil escribe la copia en claro en su caché mientras carga la miniatura y la borra al cerrar la fuente. Así que un PDF en claro existe en disco un instante por cada miniatura de PDF. El visor de PDF usa el mismo mecanismo y borra su temporal al cerrarse; al arrancar, la migración limpia la carpeta `viewer` de la caché.
- **Riesgo conocido**: los `.part` de la versión 2 que quedaron a medias en `documents/` (archivos en claro sin `.enc`) no los encuentra la migración y siguen en claro hasta que se borren a mano. Pendiente de decidir si se borran en una tanda posterior.
- **Pruebas**: cifrado y descifrado en JVM (ya en la nube). Coil y `PdfRenderer` solo en el móvil de Toms.

## 3c. Nombres (decisión de Toms, 2026-12-11)

Los archivos cifrados se llaman `<nombre>.enc`. La migración de Room actualiza `filePath` en cada fila. Los archivos en claro antiguos se detectan porque no descifran.

## 4. Otras pantallas con el mismo control

- La pantalla de progreso de la migración es nueva. Ninguna otra pantalla muestra progreso de cifrado. Sin duplicados: si HU-27 necesita la misma pantalla, la reutiliza (nivel 2 de v1.3.6).

## 5. Arquitectura y cambios

- `:core:security`: `EncryptionKeyProvider` (Keystore), `FileCipher` (AES-GCM sobre `InputStream`/`OutputStream`). Puro `javax.crypto` salvo la clave.
- `:core:data`: `FileStorage` pasa a escribir y leer cifrado (contrato igual).
- `:feature:library:data`: Room sube de versión 2 a 3 con una migración que añade `.enc` a `filePath` de cada fila (decisión de Toms, 2026-12-11: renombrar a `.enc`, la app no está en producción). El esquema se valida con el build local de Toms.
- Zona YELLOW: nuevo módulo de contenido en `:core:security` (ya existe vacío) y dependencias si hacen falta. Confirmar con Toms antes de añadir ninguna dependencia.

## 6. Pruebas

- RED en la nube (JUnit puro, sin Android): `FileCipherTest` (ida y vuelta, IV distinto cada vez, etiqueta alterada falla), `EncryptedFileStorageTest` (escribe `.part`, verifica, renombra; corte a mitad deja el original), `MigrateEncryptionUseCaseTest` (reanuda desde el último archivo; espacio insuficiente no empieza).
- Keystore y migración real: solo en el móvil de Toms (build local). Prueba manual: documentos guardados antes del cambio se abren tras actualizar.
- Compilación por módulo en la nube (retro del sprint 7).

## 7. Fuera de alcance

- Base de datos cifrada (HU-27).
- Copia de seguridad en la nube (INI-8).
- Recuperación si se pierde la clave del Keystore (ADR-0003 lo documenta como riesgo).
