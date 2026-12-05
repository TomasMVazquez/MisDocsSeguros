# ADR-0008: Patrón de presentación MVI-Lite
- Estado: Aceptado — arquitectura aprobada por Toms el 2026-12-05
- Contexto: el patrón de presentación afecta a todas las pantallas y no puede decidirse historia por historia.
- Opciones: (a) MVVM clásico (varios `StateFlow` y funciones públicas en el ViewModel); (b) MVI-Lite del General Framework IA; (c) MVI completo con reductor y librería externa.
- Decisión: (b), el que ya exige el framework. Por pantalla: `<Pantalla>UiState` (data class inmutable con todo el estado), `<Pantalla>UiAction` (sealed interface con las acciones del usuario), `<Pantalla>UiEffect` (efectos de una sola vez: navegar, abrir el diálogo de huella, compartir), `<Pantalla>ViewModel` que solo inyecta casos de uso y expone `StateFlow<UiState>` y `onAction()`, y la pareja `Route` (con estado) + `Screen` (sin estado).
- Consecuencias: un solo flujo de estado por pantalla, fácil de probar; algo más de código que MVVM clásico, pero coherente en toda la app y con las reglas del framework. Sin librerías MVI externas.
