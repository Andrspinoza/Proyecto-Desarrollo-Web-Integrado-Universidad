# Seguimiento — games (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Reglas y dominio | 🔨 PR abierto | PR_NUM | `GameRules` de michi, cuatro en línea, ajedrez (probado con perft) y salto a la cima; `Game` por turnos |
| Persistencia y test H2 | 🔨 PR abierto | PR_NUM | Tabla `games` con FKs a `students` y bloqueo pesimista al jugar |
| Capa de aplicación | 🔨 PR abierto | PR_NUM | Invitar, jugar, rendirse, consultar; aviso por `/user/queue/games` |
| Resources y endpoints | 🔨 PR abierto | PR_NUM | `/games` con pruebas HTTP |

**Siguiente paso:** frontend de los juegos y del salto a la cima con eventos PostHog

**Última actualización:** 2026-12-01 · André
