# Registro de cambios de `AGENTS.md`

Una fila por cada cambio de regla, decisión o modelo. Las decisiones están en `AGENTS.md`, sección 4.

| Fecha | Quién (persona · agente) | Cambio | Motivo |
|---|---|---|---|
| 2026-10-08 | André · Claude Code | Versión inicial de las reglas generales | Inicio del desarrollo del backend para el APF2 |
| 2026-10-11 | André · Claude Code | Repo solo de API con Maven en la raíz (D-15 reemplaza D-11); `X-Student-Id` (D-16 reemplaza D-04); tests H2 (D-14); D-03 pendiente; D-05 decidida; guía técnica movida a `docs/guia-backend.md` | Indicaciones del profesor del 8 y 11-oct; límite de 32 KB de Codex |
| 2026-10-11 | André · Claude Code | B0 y B1 marcadas como entregadas en la tabla de estado; Fernando puede empezar B2 | PR #2 fusionado; B1 en el PR siguiente |
| 2026-10-15 | André · Claude Code | Indicaciones del profesor del 15-oct en la sección 13: CQRS, varios contextos delimitados, Swagger y criterio de evaluación | Clase y conversación con el profesor del 15-oct |
| 2026-10-15 | André · Claude Code | D-17: chat en tiempo real por WebSocket (STOMP) y su contrato en la guía, 8.6 | El diseño de `messaging` solo contemplaba REST; un chat debe entregar al instante |
| 2026-10-19 | André · Claude Code | B5 entregada: capa de aplicación de `iam` como modelo; D-03 y la pregunta frecuente de la capa de aplicación actualizadas; panel y guía (sección 4) apuntan a `iam` | La capa de aplicación de cada módulo se copia de `iam` |
| 2026-10-16 | André · Claude Code | Sección 2 sin tablas de estado: el estado vive solo en `docs/seguimiento/README.md`; D-03 decidida con la estructura CQRS; piezas B5 a B7 | Evitar dos fuentes de estado que se contradigan; PR #4, #5 y #7 fusionados |
| 2026-10-15 | André · Claude Code | Reglas para partir el trabajo en PR («Punto de PR») y archivos `docs/seguimiento/<modulo>.md` | Los agentes no sabían dónde cortar un PR y el avance solo constaba en commits y PR, ilegibles sin `gh` |
| 2026-10-21 | André · Claude Code | Lista «Antes de abrir el PR: errores frecuentes» en la sección 6 y recordatorio en la plantilla de PR de listar todos los commits | Errores repetidos en los PR del equipo (commits que no compilan solos, descripciones desactualizadas, seguimiento sin número de PR, plantilla incompleta) |
| 2026-10-21 | André · Claude Code | Punto 11 de «Antes de abrir el PR»: `ApplicationStartupTest` arranca la aplicación completa en `./mvnw test` | `main` quedó sin arrancar por una fachada sin implementación (PR #28) y los tests con repositorios falsos no lo detectaron |
| 2026-11-18 | André | D-18 (verificación de correo), D-19 (llamadas WebRTC), D-20 (despliegue en Contabo con K3s; reemplaza el hosting de D-09) y D-21 (aviso de match). `IamContextFacade` suma `isEmailVerified` e `isEmailVerificationRequired`; `ProfilesContextFacade` suma `firstNameOfStudent`; `Student` emite `StudentRegisteredEvent` | Requisitos del producto para el APF3 y despliegue del equipo |
| 2026-11-19 | André | D-16 reemplazada por D-22 (JWT): login, filtro HTTP y autorización STOMP; páginas de prueba con inicio de sesión | PR #42 fusionado; `calls` y `notifications` sobre JWT |
| 2026-11-29 | André | D-23 (PostHog), D-24 (preferencia de género) y D-25 (admiradores) | Medir el uso y filtrar Descubrir |
| 2026-11-30 | André | D-26 a D-28 | Correo, socializar, pagos |
| 2026-12-01 | André | D-29 | Momentos detrás de bandera |
| 2026-12-01 | André | D-30 | Juegos del chat detrás de bandera |
| 2026-12-01 | André | D-31 | Mercado detrás de bandera |
| 2026-12-01 | André | D-25 reemplazada por D-32: las solicitudes recibidas se ven completas para todos | Pedido de André: Premium no bloquea lo básico |
| 2026-12-01 | André | D-33 | Confesiones detrás de bandera |
| 2026-12-02 | André | D-34 | Extras del chat detrás de bandera |
| 2026-12-02 | André | D-35 | Repositorio académico detrás de bandera |
| 2026-12-02 | André | D-36 y D-37 | Eliminar cuenta y términos |
| 2026-12-02 | André | D-38 y registro de cambios movido a `docs/` | Menores en la universidad; `AGENTS.md` pasaba de 32 KB |
| 2026-12-03 | André | D-39 | Cupo de solicitudes del plan gratis y solicitudes entre universidades (se registró primero como D-36, número ya usado por eliminar cuenta) |
| 2026-12-03 | André | D-40 | Bandeja de avisos |
| 2026-12-03 | André | D-41 | Borrar mensajes en el chat privado |
| 2026-12-03 | André | D-42 | Libro de Reclamaciones virtual |
