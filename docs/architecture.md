# Arquitectura: MisDocsSeguros

- Estado: APROBADA por Toms el 2026-12-05 (sprint 0 cerrado)
- Entradas: docs/vision.md, docs/roadmap.md, docs/iniciativas/, docs/design/ y General Framework IA (AGENTS.md)

## Requisitos no funcionales (de la visión y el roadmap)

| Requisito | Decisión de arquitectura |
| --- | --- |
| Privacidad: los documentos no salen del móvil | Sin capa de red ni permiso INTERNET en el MVP (ADR-0002) |
| Seguridad de documentos sensibles | Cifrado local con clave en Android Keystore (ADR-0003); bloqueo biométrico (ADR-0004); FLAG_SECURE y sin copia de seguridad del sistema (ADR-0007) |
| Estabilidad ≥ 99,5 % de sesiones sin crashes | Pruebas por capa del framework, CI y medición con Android vitals sin SDK de terceros |
| Funciona sin conexión | Todo es local por diseño |
| Español e inglés, inglés por defecto | Recursos de texto `values/` (inglés) y `values-es/` (español) |
| Accesibilidad | Reglas del framework (texto al 150-200 %, 48 dp, TalkBack) y sistema de diseño aprobado |

## Stack y framework técnico

General Framework IA v1.0 (ADR-0001): Kotlin, JDK 21, `minSdk 26`, Jetpack Compose + Material 3, MVI-Lite (ADR-0008), Navigation 3, Koin (Constructor DSL), Room, DataStore, arquitectura Onion Core + Feature.

Paquete: `com.applications.toms.misdocsseguros` (applicationId y namespace de `:app`; los módulos usan `com.applications.toms.misdocsseguros.<módulo>`), según el paquete base de todos los proyectos Android de Toms.

Ajustes al framework para esta app (todos con ADR):
- Se omiten Retrofit, OkHttp, la tabla Outbox y la sincronización con WorkManager (ADR-0002).
- Se añade el módulo `:core:security` (ADR-0003).

## Patrón de presentación (ADR-0008)

MVI-Lite del General Framework IA en todas las pantallas:

- `UiState`: un único objeto inmutable con todo lo que la pantalla muestra.
- `UiAction`: lo que hace el usuario (pulsar, escribir, elegir).
- `UiEffect`: sucesos de una sola vez (navegar, abrir el diálogo de huella, abrir el menú de compartir).
- `ViewModel`: recibe acciones con `onAction()`, llama solo a casos de uso y publica el estado.
- `Route` + `Screen`: `Route` conecta Koin y el ciclo de vida; `Screen` solo dibuja.

## Diagramas

Los diagramas usan Mermaid (se ven en GitHub y en `docs/architecture-diagrams.html`). Los diagramas de clases detallados no van aquí: los hace el Planner del framework en el `spec.md` de cada épica.

### D1 · Módulos y dependencias

```mermaid
graph TD
  app[":app"]
  lock[":feature:lock"]
  library[":feature:library"]
  scanner[":feature:scanner"]
  share[":feature:share"]
  ui[":core:ui"]
  data[":core:data"]
  security[":core:security"]
  domain[":core:domain"]
  app --> lock & library & scanner & share
  app --> ui & data & security
  lock --> ui & security & domain
  library --> ui & data & domain
  scanner --> ui & data & domain
  share --> ui & domain
  share --> library
  data --> security & domain
  security --> domain
  ui --> domain
```

`:feature:share` solo usa el `domain` de la biblioteca (para leer el documento), nunca su `data` ni su `presentation`.

### D2 · Flujo de datos por capas (ejemplo: biblioteca)

```mermaid
graph LR
  subgraph presentation["presentation"]
    S["LibraryScreen"] -- "UiAction" --> VM["LibraryViewModel"]
    VM -- "StateFlow UiState" --> S
    VM -- "UiEffect" --> S
  end
  subgraph domainLayer["domain"]
    UC["ObserveDocumentsUseCase / SaveDocumentUseCase"]
    RI["DocumentRepository (interfaz)"]
  end
  subgraph dataLayer["data"]
    RImpl["DocumentRepositoryImpl"]
    DAO["DocumentDao (Room + SQLCipher)"]
    FS["EncryptedFileStore"]
  end
  VM --> UC --> RI
  RImpl -. implementa .-> RI
  RImpl --> DAO
  RImpl --> FS
  FS --> KS["KeystoreCipher (:core:security)"]
```

La pantalla nunca toca `data`; el ViewModel solo conoce casos de uso; la base de datos es la única fuente de verdad y la lista se actualiza sola con `Flow`.

### D3 · Secuencia: desbloquear la app

```mermaid
sequenceDiagram
  actor U as Usuario
  participant LS as LockScreen
  participant VM as LockViewModel
  participant BP as BiometricPrompt (sistema)
  participant KS as Keystore
  participant DB as Base de datos cifrada
  U->>LS: Abre la app o vuelve de segundo plano
  LS->>VM: UiAction.OnUnlockClick
  VM-->>LS: UiEffect.ShowBiometricPrompt
  LS->>BP: Mostrar diálogo (huella o PIN del móvil)
  BP-->>LS: Autenticación correcta
  LS->>VM: UiAction.OnAuthenticated
  VM->>KS: Obtener la clave de la base de datos
  KS-->>VM: Clave disponible
  VM->>DB: Abrir con la clave
  VM-->>LS: UiEffect.NavigateToLibrary
  Note over BP,LS: Si falla o se cancela, se queda en la pantalla de bloqueo
```

### D4 · Secuencia: guardar un documento escaneado y cifrado

```mermaid
sequenceDiagram
  actor U as Usuario
  participant SC as ScannerScreen
  participant ML as ML Kit Document Scanner
  participant VM as ScannerViewModel
  participant UC as SaveDocumentUseCase
  participant R as DocumentRepository
  participant FS as EncryptedFileStore
  participant DB as Room (SQLCipher)
  U->>SC: Pulsa «Escanear»
  SC->>ML: Abrir escáner
  ML-->>SC: PDF temporal (páginas recortadas)
  U->>SC: Escribe nombre y elige categoría
  SC->>VM: UiAction.OnSaveClick
  VM->>UC: Guardar(nombre, categoría, PDF temporal)
  UC->>R: save(...)
  R->>FS: Cifrar y guardar PDF y miniatura (AES-256-GCM)
  FS-->>R: Rutas cifradas
  R->>DB: Insertar metadatos
  R-->>UC: Result.Success
  UC-->>VM: Result.Success
  VM->>VM: Borrar el PDF temporal
  VM-->>SC: UiEffect.NavigateBack y mensaje «Documento guardado»
```

## Módulos y dependencias

| Módulo | Responsabilidad | Depende de |
| --- | --- | --- |
| `:app` | Raíz de composición: Koin, `NavDisplay`, tema, bloqueo al volver de segundo plano | Todos |
| `:core:domain` | `Result`, `DataError`, `AppDispatchers` | — |
| `:core:data` | Base de datos Room (cifrada), DataStore, almacén de archivos cifrados | `:core:domain`, `:core:security` |
| `:core:security` | Clave en Keystore, cifrado y descifrado de archivos, clave de la base de datos, `BiometricPrompt` | `:core:domain` |
| `:core:ui` | Sistema de diseño (`designsystem`), `UiText`, utilidades de accesibilidad | `:core:domain` |
| `:feature:lock` | Bienvenida, configuración y pantalla de bloqueo (INI-2) | core |
| `:feature:library` | Biblioteca, categorías, importar, visor (INI-3) | core |
| `:feature:scanner` | Escaneo y conversión a PDF (INI-4) | core |
| `:feature:share` | Hoja de compartir y marca de agua (INI-5) | core, `:feature:library:domain` |

Cada `:feature:*` se divide en `domain`, `data` y `presentation`, como exige el framework.

## Modelo de datos

- `Document`: id, nombre, categoryId, tipo (PDF o imagen), número de páginas, fecha de creación y de modificación, ruta del archivo cifrado, ruta de la miniatura cifrada.
- `Category`: id, nombre, clave de icono, esPredefinida, orden. Predefinidas: Identidad, Trabajo, Vehículo, Salud, Otros (nombres traducidos con recursos; las del usuario se guardan tal cual).
- Relación: una categoría tiene muchos documentos; al borrar una categoría propia, sus documentos pasan a "Otros".

## Almacenamiento

| Dato | Dónde | Cómo |
| --- | --- | --- |
| Metadatos de documentos y categorías | Room en almacenamiento interno | Base de datos cifrada (ADR-0003) |
| Archivos (PDF, imágenes, miniaturas) | `filesDir/docs/` interno | Un archivo cifrado por documento (AES-256-GCM) |
| Preferencias (bloqueo activado, primer uso) | DataStore | Sin datos sensibles |
| Copias para compartir | `cacheDir/share/` | Temporales; se borran al terminar de compartir y al iniciar la app |

## Seguridad

- Clave maestra AES-256 generada y guardada en Android Keystore; nunca sale del dispositivo ni se exporta.
- Desbloqueo con `BiometricPrompt` (huella) y respaldo con el PIN, patrón o contraseña del propio móvil (ADR-0004, aceptado). La app exige que el móvil tenga bloqueo de pantalla y no guarda ningún PIN.
- `FLAG_SECURE` en la ventana: oculta la app en la vista de recientes y bloquea capturas de pantalla (ADR-0007).
- Sin copia de seguridad del sistema ni transferencia entre dispositivos (ADR-0007).
- Permisos: `USE_BIOMETRIC` y `CAMERA` (HU-23: se pide solo al hacer una foto; la cámara es la del sistema y la foto pasa por un `FileProvider` privado de `cache/camera/`). Sin `INTERNET`, sin permisos de almacenamiento (se usa el selector de fotos y de archivos del sistema), sin `CAMERA` si el escáner usa la interfaz de ML Kit (ADR-0005).

## Dependencias externas permitidas

| Librería | Motivo |
| --- | --- |
| Las del General Framework IA salvo red y WorkManager | Base técnica aprobada |
| `androidx.biometric` | Desbloqueo con huella (INI-2) |
| SQLCipher para Android | Cifrado de la base de datos Room (ADR-0003) |
| ML Kit Document Scanner (Google Play services) | Escaneo con detección de bordes y PDF (ADR-0005) |

Cualquier otra dependencia es zona YELLOW: requiere ADR y aprobación.

## Mapa iniciativas → módulos

| Iniciativa | Módulos |
| --- | --- |
| INI-1 Base técnica | `:app`, `:core:*` |
| INI-2 Bloqueo y cifrado | `:core:security`, `:feature:lock`, `:app` |
| INI-3 Biblioteca | `:feature:library`, `:core:data` |
| INI-4 Escanear a PDF | `:feature:scanner` |
| INI-5 Marca de agua | `:feature:share` |
| INI-6 Publicación | `:app` (manifiesto, iconos), ficha de la Play Store |

## Riesgos técnicos

| Riesgo | Mitigación |
| --- | --- |
| Si se pierde la clave del Keystore (restablecer el móvil, cambiar la seguridad del dispositivo), los documentos no se pueden descifrar | Avisar en la bienvenida de que no hay copia en la nube en el MVP; INI-8 resolverá las copias |
| Rendimiento al cifrar PDF grandes | Cifrado por flujo (streaming) en un hilo de E/S; prueba con archivos de 20 MB |
| ML Kit depende de Google Play services | Detectar si no está disponible y ofrecer solo importar (ADR-0005) |
| La marca de agua en un PDF obliga a convertir sus páginas en imagen | Aceptable: la copia compartida no necesita texto seleccionable (ADR-0006) |
| Los nombres de las categorías predefinidas deben traducirse | Guardar una clave fija y mostrar el texto desde recursos |

## ADR

- ADR-0001 Base técnica: General Framework IA (aceptado)
- ADR-0002 Sin capa de red ni sincronización en el MVP (aceptado)
- ADR-0003 Cifrado local con Android Keystore y SQLCipher (aceptado)
- ADR-0004 Desbloqueo con huella y credencial del dispositivo (aceptado)
- ADR-0005 Escaneo con ML Kit Document Scanner (aceptado)
- ADR-0006 PDF y marca de agua con APIs de la plataforma (aceptado)
- ADR-0007 FLAG_SECURE y sin copia de seguridad del sistema (aceptado)
- ADR-0008 Patrón de presentación MVI-Lite (aceptado)
