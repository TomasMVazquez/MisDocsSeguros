# Guía de publicación

Esta página cubre la clave de subida y el AAB. Los pasos en la Play Console están en [`guia-publicacion-play-console.md`](guia-publicacion-play-console.md).

## Clave de subida (una sola vez)
Play App Signing custodia la clave final; tú firmas cada AAB con una clave de subida.

```
keytool -genkeypair -v -keystore upload-keystore.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

- Guarda `upload-keystore.jks` **fuera del repositorio** (por ejemplo `C:\Users\<tú>\claves\`) y haz una copia en otro disco o gestor de contraseñas. Sin ella no puedes subir actualizaciones (Play permite restablecerla, pero es lento).
- Nunca la subas a Git: `.gitignore` ya excluye `*.jks`, `*.keystore` y `local.properties`.

## Configurar la firma
En `local.properties` (no se versiona) o como variables de entorno:

```
UPLOAD_STORE_FILE=C:/Users/<tú>/claves/upload-keystore.jks
UPLOAD_STORE_PASSWORD=...
UPLOAD_KEY_ALIAS=upload
UPLOAD_KEY_PASSWORD=...
```

Sin las cuatro, `bundleRelease` falla con un mensaje que lo explica. `-PskipSigning` genera un AAB sin firmar (lo usa el CI).

## Generar el AAB
```
./gradlew bundleRelease
```
Resultado: `app/build/outputs/bundle/release/app-release.aab`.

## Versión
`APP_VERSION_CODE` y `APP_VERSION_NAME` en `gradle.properties`; sube ambos en cada lanzamiento (el código de versión no puede repetirse en Play).

## Versión de depuración
`assembleDebug` instala `…misdocsseguros.debug` (versión `1.0.0-debug`) junto a la de lanzamiento, sin `FLAG_SECURE`, para hacer capturas de la ficha.
