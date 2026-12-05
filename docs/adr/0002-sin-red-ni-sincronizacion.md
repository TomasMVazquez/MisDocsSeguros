# ADR-0002: Sin capa de red ni sincronización en el MVP
- Estado: Aceptado — arquitectura aprobada por Toms el 2026-12-05
- Contexto: la visión exige que los documentos se guarden solo en el móvil; la nube es la fase 2 (INI-8). El framework incluye por defecto Retrofit, OkHttp, Outbox y WorkManager.
- Opciones: (a) incluir la capa de red sin usarla; (b) omitirla y no declarar el permiso INTERNET.
- Decisión: (b). En el bootstrap no se crean los builders de Retrofit/OkHttp, ni `SyncOutboxEntity`, ni WorkManager.
- Consecuencias: la app puede declarar en la Play Store que no envía datos; menos código y dependencias (YAGNI). INI-8 deberá reintroducir la red con un ADR nuevo.
