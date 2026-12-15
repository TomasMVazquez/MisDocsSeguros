# Feature Spec: HU-37 · Icono de la app

- **Status**: `APPROVED` (Toms, 2026-12-15)
- **Branch**: `HU-37-icono-app` (sale de `sprint/16`, PR hacia `sprint/16`)
- **Feature Footprint**: `UI_ONLY` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:app` (recursos y manifiesto)
- **Diseño**: `docs/design/mockups/HU-37.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-15`

## 1. Problema y objetivos
La app no tiene icono de lanzador: el manifiesto no declara `android:icon` y no hay `mipmap`. Toms aportó el diseño (2026-12-15): cuadrado oscuro con un DNI blanco, línea de escaneo cian, cuatro esquinas de enfoque y un candado. Respondió que sí, que el icono también hay que ajustarlo en la app.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: El manifiesto declara `android:icon` y `android:roundIcon` con un icono adaptable (`<adaptive-icon>` con capas `background`, `foreground` y `monochrome`) en `mipmap-anydpi/`. Como `minSdk` es 26, no hacen falta PNG antiguos.
- [ ] AC2: El primer plano (DNI, línea, esquinas y candado) cabe en la zona segura de 66 × 66 dp de la capa de 108 × 108 dp y no se recorta con ninguna máscara (círculo, cuadrado redondeado, gota).
- [ ] AC3: El fondo es el degradado oscuro del diseño, a sangre, sin esquinas redondeadas ni borde propios (la máscara del sistema los pone).
- [ ] AC4: La capa `monochrome` (Android 13 o superior, iconos temáticos) es el DNI, la línea, las esquinas y el candado en una sola tinta.
- [ ] AC5: Existe `docs/store/icono-512.png` (512 × 512 px, 32 bits, sin esquinas redondeadas ni sombra), generado de los mismos vectores, para subirlo a la Play Console.
- [ ] AC6: Una prueba de política (`ManifestPolicyTest`) falla si el manifiesto pierde `android:icon` o `roundIcon`.
- [ ] AC7: Los recursos son vectoriales (`VectorDrawable`), sin imágenes raster en la app; el nombre mostrado sigue siendo «MisDocsSeguros».

### Fuera de alcance
- Cambiar el icono según el modo claro u oscuro; versiones animadas; el icono de notificaciones (la app no tiene).

## 2. Preguntas para Toms
1. **Redibujado**: la imagen es un raster con la esquina redondeada, el brillo y la sombra dentro. Para el icono adaptable la rehago en vectores (sin brillo ni sombra, con la línea cian y el color de las esquinas planos). Se parecerá, no será idéntica. ¿Tienes el archivo original sin el marco ni la sombra, o capas separadas? Si no, sigo con el redibujado.
2. **Icono temático**: en Android 13 o superior, si el usuario activa los iconos temáticos, el icono pasa a un solo color. ¿Bien?

## 3. Diseño técnico
Capas en `:core:ui/src/main/res/drawable/` (`ic_launcher_background.xml` con degradado, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`), porque `ArchitectureBoundaryTest` y la regla v1.3.7 reservan todos los `drawable` a `:core:ui`. Los `mipmap-anydpi/ic_launcher.xml` y `ic_launcher_round.xml` se quedan en `:app` (la regla v1.3.7 lo permite para `mipmap`). Los textos no cambian. `docs/store/icono-512.png` se genera de los mismos vectores (primer plano sobre el degradado, recorte 72 × 72 del lienzo de 108).

## 4. Pruebas
- Cloud (JVM): `ManifestPolicyTest` (AC6); `lint` comprueba el icono adaptable. Local (Toms): ver el icono en el lanzador con tres máscaras distintas y en modo temático.
