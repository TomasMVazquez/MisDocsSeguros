# ADR-0003: Cifrado local con Android Keystore y SQLCipher
- Estado: Aceptado — decisión de Toms el 2026-12-05
- Contexto: decisión del sponsor de cifrar los documentos en el dispositivo además del bloqueo (INI-2).
- Opciones: (a) solo bloqueo de la app; (b) cifrar solo los archivos; (c) cifrar archivos y base de datos.
- Decisión: (c). Clave maestra AES-256 en Android Keystore; archivos con AES-256-GCM usando `javax.crypto` (sin librería extra); base de datos Room cifrada con SQLCipher, con su clave guardada cifrada por la clave del Keystore. Nuevo módulo `:core:security`.
- Consecuencias: los nombres y categorías de los documentos también quedan protegidos. Si se pierde la clave del Keystore, los datos no se recuperan (riesgo documentado). SQLCipher es una dependencia nueva (zona YELLOW): verificar la versión estable actual antes del bootstrap.
