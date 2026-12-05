# ADR-0004: Desbloqueo con huella y credencial del dispositivo
- Estado: Aceptado — opción (a), decisión de Toms el 2026-12-05
- Contexto: el MVP exige bloqueo con huella o PIN (INI-2). El flujo F1 del diseño menciona "Crear PIN".
- Opciones: (a) PIN o patrón del propio móvil como respaldo de la huella (`BiometricPrompt` con credencial del dispositivo); (b) PIN propio de la app guardado por la app.
- Decisión: (a). Es más seguro (Android gestiona los intentos y el bloqueo), más simple y evita guardar un PIN. Consecuencia: el flujo F1 pasa a "Activar desbloqueo" en lugar de "Crear PIN", y la app exige que el móvil tenga bloqueo de pantalla.
- Alternativa (b): un PIN distinto al del móvil, a costa de más código y de gestionar los intentos fallidos.
