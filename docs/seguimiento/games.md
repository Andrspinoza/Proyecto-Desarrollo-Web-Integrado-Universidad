# Seguimiento — games (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Reglas y dominio | 🔨 PR abierto | #73 | `GameRules` de michi, cuatro en línea, ajedrez (probado con perft) y salto a la cima; `Game` por turnos |
| Persistencia y test H2 | 🔨 PR abierto | #73 | Tabla `games` con FKs a `students` y bloqueo pesimista al jugar |
| Capa de aplicación | 🔨 PR abierto | #73 | Invitar, jugar, rendirse, consultar; aviso por `/user/queue/games` |
| Resources y endpoints | 🔨 PR abierto | #73 | `/games` con pruebas HTTP |
| Turno con plazo | 🔨 PR abierto | PR_NUM | 3 min (10 en salto a la cima); barrido cada 30 s; `turnDeadline` en la respuesta |

**Siguiente paso:** frontend de los juegos y del salto a la cima con eventos PostHog

**Última actualización:** 2026-12-01 · André
