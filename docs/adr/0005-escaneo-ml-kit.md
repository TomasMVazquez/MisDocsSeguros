# ADR-0005: Escaneo con ML Kit Document Scanner
- Estado: Sustituido por ADR-0009 (2026-12-14) — nunca se implementó; antes: Aceptado, dependencia aprobada por Toms el 2026-12-05
- Contexto: INI-4 exige escanear con detección de bordes, varias páginas y PDF, sin enviar datos fuera del móvil.
- Opciones: (a) ML Kit Document Scanner de Google; (b) CameraX con detección de bordes propia.
- Decisión: (a). Ofrece interfaz de escaneo completa, recorte y salida en PDF o JPEG procesando en el dispositivo; no requiere permiso de cámara en la app. Reduce el esfuerzo de INI-4 frente a (b).
- Consecuencias: depende de Google Play services; si no está disponible, la app solo ofrece importar. Antes de implementar, verificar en la documentación oficial qué datos recoge el módulo y reflejarlo en la sección de seguridad de los datos de la Play Store.
