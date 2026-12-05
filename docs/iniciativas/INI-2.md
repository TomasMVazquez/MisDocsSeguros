# INI-2: Bloqueo con huella o PIN
- Objetivo al que contribuye: OBJ-1 y OBJ-2 (confianza para usar la app con documentos sensibles)
- Problema u oportunidad: cualquiera con el móvil desbloqueado podría ver el DNI o las nóminas.
- Resultado esperado: el 100 % de los accesos a la app requieren huella, PIN o el bloqueo del sistema.
- Alcance: bloqueo al abrir y al volver de segundo plano, huella con el PIN, patrón o contraseña del propio móvil como respaldo (ADR-0004), ocultar contenido en la vista de apps recientes, y cifrado de los documentos guardados en el dispositivo (decisión del sponsor, 2026-12-05).
- Fuera de alcance: cuentas de usuario, recuperación en la nube.
- Priorización: RICE 80 (R 100 · I 2 · C 80 % · E 2; el esfuerzo sube de 1 a 2 semanas al incluir el cifrado).
- Épicas: EP-4 Desbloqueo biométrico y PIN · EP-5 Protección en segundo plano y recientes · EP-17 Cifrado de documentos en el dispositivo
- Dependencias y riesgos: mockups del Diseñador para cada historia con interfaz (se hacen en su refinamiento). Depende de INI-3. Riesgo: si el móvil se restablece o se quita su bloqueo de pantalla, la clave del Keystore puede invalidarse y los documentos no se recuperan (no hay copia en la nube en el MVP); se avisa en la bienvenida.
- DOR: [x] objetivo [x] alcance [x] prioridad [x] riesgos [x] épicas
