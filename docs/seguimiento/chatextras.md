# Seguimiento — chatextras (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio y tests | 🔨 PR abierto | PR_NUM | `ChatMedia` (sticker, voz, foto de una vista), `ChatReaction` y reconocimiento de archivos por sus bytes |
| Persistencia y test H2 | 🔨 PR abierto | PR_NUM | Tablas `chat_media` y `chat_reactions`; fachada `MessagingContextFacade` |
| Capa de aplicación | 🔨 PR abierto | PR_NUM | Enviar, abrir la foto una vez, reaccionar y avisar por `/user/queue/chat-extras` |
| Resources y endpoints | 🔨 PR abierto | PR_NUM | `/chat-extras` con pruebas HTTP |

**Siguiente paso:** frontend de los extras del chat

**Última actualización:** 2026-12-02 · André