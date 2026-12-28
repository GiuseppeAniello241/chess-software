# Salas de ajedrez

Proyecto de Ingeniería de Software 2 (ULPGC). Giuseppe Aniello.

Es un sistema para que dos personas jueguen al ajedrez desde el navegador. Una crea una sala, la otra entra con un código y las jugadas quedan guardadas para poder consultarlas después.

El objetivo de la entrega es separar bien el frontend del backend, comunicarlos con un contrato claro y aplicar arquitectura hexagonal en los dos.

## Contenido

- [Compilar y ejecutar](#compilar-y-ejecutar)
- [Cómo se juega](#cómo-se-juega)
- [Capturas](#capturas)
- [Arquitectura del sistema](#arquitectura-del-sistema)
- [Arquitectura del backend](#arquitectura-del-backend)
- [Arquitectura del frontend](#arquitectura-del-frontend)
- [Contrato de comunicación](#contrato-de-comunicación)
- [Modelo de datos](#modelo-de-datos)
- [Reglas de ajedrez](#reglas-de-ajedrez)
- [Idea propia](#idea-propia)
- [Verificación](#verificación)
- [Límites conocidos](#límites-conocidos)

## Compilar y ejecutar

Hace falta un JDK 21 o posterior y conexión a internet la primera vez, para descargar las dependencias. No hace falta instalar Maven ni una base de datos.

### Desde IntelliJ IDEA

1. Abrir la carpeta que contiene este README como proyecto de Maven.
2. Ejecutar `chess.Main`, en el módulo `backend`.
3. Ejecutar `chess.web.Main`, en el módulo `frontend`.
4. Abrir <http://localhost:8080>.

### Desde la consola

En Windows, en esta misma carpeta:

```powershell
.\mvnw.cmd package
```

Después, cada programa en su propia consola:

```powershell
.\mvnw.cmd compile exec:java -pl backend
```

```powershell
.\mvnw.cmd compile exec:java -pl frontend
```

En Linux y Mac es igual, cambiando `.\mvnw.cmd` por `./mvnw`. Si Maven no encuentra Java hay que definir la variable `JAVA_HOME`.

### Configuración

Se cambia con variables de entorno. Todas son opcionales.

| Variable | Programa | Valor por defecto | Para qué sirve |
|---|---|---|---|
| `CHESS_PORT` | backend | `7070` | Puerto del servidor |
| `CHESS_DB` | backend | `data/chess.db` | Fichero de la base de datos, se crea solo |
| `CHESS_WEB_ORIGIN` | backend | `http://localhost:8080` | Dirección de la página, la única a la que se permite llamar al servidor desde el navegador |
| `CHESS_WEB_PORT` | frontend | `8080` | Puerto de la página |
| `CHESS_SERVER` | frontend | `http://localhost:7070` | Dirección del servidor que usa la página |

Si se cambia un puerto hay que cambiar también la dirección correspondiente en el otro programa.

### Dependencias

| Dependencia | Versión | Uso |
|---|---|---|
| Javalin | 7.3.0 | HTTP y WebSocket en el backend |
| Jackson | 2.23.0 | Convertir objetos a JSON |
| SQLite JDBC | 3.55.0.0 | Base de datos |
| SLF4J Simple | 2.0.20 | Mensajes de Javalin por consola |
| JUnit | 6.1.3 | Pruebas |

El frontend no usa ninguna librería, solo HTML, CSS, JavaScript y el servidor HTTP que trae el JDK.

## Cómo se juega

1. Se escribe un nombre para entrar.
2. Un jugador crea una sala y le pasa el código al otro. Lleva las blancas.
3. El otro escribe el código, o elige la sala en la lista de salas que esperan rival. Lleva las negras y la partida empieza al entrar.
4. Se pulsa una pieza, se marcan sus destinos posibles y se pulsa uno de ellos.

Para probarlo en un solo ordenador basta con abrir dos pestañas, porque cada una guarda su propio usuario.

Con <http://localhost:8080/?demo> se puede ver la página sin arrancar el backend. Se sigue una partida ya preparada contra un rival simulado.

## Capturas

Tablero durante una partida. Se ha elegido el caballo de f3 y se marcan las casillas a las que puede ir:

![Tablero con una pieza elegida](docs/tablero.jpg)

Sala recién creada, con el código para el rival:

![Sala esperando al rival](docs/crear-sala.jpg)

Pantalla del segundo jugador, que puede entrar con el código o desde la lista:

![Lista de salas](docs/unirse.jpg)

Partidas guardadas:

![Histórico de partidas](docs/historico.jpg)

Repaso de una partida jugada a jugada:

![Repaso de una partida](docs/repaso.jpg)

## Arquitectura del sistema

```mermaid
flowchart LR
    A[Navegador del jugador 1]
    B[Navegador del jugador 2]
    F[Frontend<br>puerto 8080]
    S[Backend<br>puerto 7070]
    D[(SQLite<br>data/chess.db)]
    F -- HTML, CSS y JavaScript --> A
    F -- HTML, CSS y JavaScript --> B
    A <-- HTTP y WebSocket --> S
    B <-- HTTP y WebSocket --> S
    S -- JDBC --> D
```

Son dos programas independientes:

- El **frontend** es la página. Muestra el tablero, recoge lo que hace el jugador y dibuja lo que responde el servidor. Su parte en Java (`chess.web`) solo envía los ficheros de la página al navegador.
- El **backend** decide todo lo importante: quién está en cada sala, de quién es el turno, qué jugadas son válidas y cuándo termina la partida. Es el único que usa la base de datos.

Las acciones se piden por HTTP. El WebSocket solo se usa para avisar, por ejemplo de que el rival ha movido.

## Arquitectura del backend

Está en `backend/src/main/java/chess`. Las dependencias van siempre hacia dentro: los adaptadores conocen la aplicación, la aplicación conoce el dominio y el dominio no conoce a nadie.

```mermaid
flowchart LR
    subgraph EN["Adaptadores de entrada"]
        R[UserRoutes<br>RoomRoutes<br>GameRoutes]
    end
    subgraph AP["Aplicación"]
        PI[Puertos de entrada<br>CreateRoom, JoinRoom,<br>PlayMove...]
        SV[UserService<br>RoomService<br>GameService]
        PO[Puertos de salida<br>GameRepository,<br>RoomNotifier...]
    end
    DO[Dominio<br>Game, Room, Position]
    subgraph SA["Adaptadores de salida"]
        SQ[Sqlite...Repository]
        WS[WebSocketNotifier]
    end
    R --> PI
    SV -. implementa .-> PI
    SV --> DO
    SV --> PO
    SQ -. implementa .-> PO
    WS -. implementa .-> PO
```

| Parte | Paquete | Clases principales |
|---|---|---|
| Dominio | `domain` | `Game`, `Room`, `User`, `Move`, `Position`, `Piece`, y las clases `...Movement` con el movimiento de cada pieza |
| Puertos de entrada | `application.port.in` | `RegisterUser`, `CreateRoom`, `JoinRoom`, `FindRooms`, `PlayMove`, `Resign`, `FindGames` |
| Casos de uso | `application` | `UserService`, `RoomService`, `GameService` |
| Puertos de salida | `application.port.out` | `UserRepository`, `RoomRepository`, `GameRepository`, `RoomNotifier`, `RoomCodeGenerator` |
| Adaptadores de entrada | `adapter.rest` | `UserRoutes`, `RoomRoutes`, `GameRoutes`, `ErrorHandler` |
| Adaptadores de salida | `adapter.sqlite`, `adapter.websocket`, `adapter.random` | `SqliteGameRepository`, `WebSocketNotifier`, `RandomCodeGenerator`... |

`Main` crea los adaptadores y se los pasa a los casos de uso. Ni el dominio ni los casos de uso importan Javalin, Jackson o JDBC. Por eso la prueba `RoomsAndGamesTest` puede ejecutar los mismos casos de uso con repositorios en memoria.

El movimiento de las piezas usa el patrón Strategy: `Movement` es la interfaz y `SlidingMovement`, `StepMovement` y `PawnMovement` son las distintas formas de moverse.

## Arquitectura del frontend

Está en `frontend/src/main/resources/web`. Es la misma idea en pequeño.

| Parte | Carpeta | Ficheros principales |
|---|---|---|
| Modelo | `model` | `gameSession.js` (sala y partida actuales), `replay.js` (repaso de una partida) |
| Casos de uso | `application/command` | `createRoom.js`, `joinRoom.js`, `playMove.js`, `resignGame.js`, `resumeGame.js`... |
| Puertos | `application/port` | `chessService.js` (peticiones), `roomEvents.js` (avisos) |
| Interfaz | `adapter/ui` | `lobbyView.js`, `gameView.js`, `board.js`, `replayView.js`... |
| Comunicación | `adapter/http`, `adapter/websocket` | `httpChessService.js`, `webSocketRoomEvents.js` |
| Doble en memoria | `adapter/memory` | `inMemoryChessService.js`, `inMemoryRoomEvents.js` |

- Cada acción del jugador es un comando con un método `execute()` (patrón Command).
- Las pantallas se apuntan a `GameSession` y se repintan cuando cambia (patrón Observer).
- Ninguna pantalla hace peticiones de red. Los comandos usan los puertos y `main.js` elige qué adaptadores hay detrás.

El modo `?demo` es la prueba de que el adaptador se puede sustituir: cambia los dos adaptadores de comunicación por los que están en memoria, sin tocar los comandos ni las pantallas.

## Contrato de comunicación

### Peticiones HTTP

Los cuerpos son JSON. Las acciones de un jugador llevan la cabecera `X-User-Id` con el identificador que devuelve el registro.

| Petición | Cuerpo | Respuesta |
|---|---|---|
| `POST /users` | `{"name"}` | 201, usuario con su `id` |
| `GET /rooms` | | 200, salas que esperan rival |
| `POST /rooms` | vacío, o `{"from": {"gameId", "ply"}}` | 201, sala con su código |
| `GET /rooms/{code}` | | 200, sala |
| `POST /rooms/{code}/players` | | 200, sala con el `gameId` de la partida que empieza |
| `GET /games` | | 200, resumen de las partidas guardadas |
| `GET /games/{id}` | | 200, estado de la partida |
| `GET /games/{id}/moves` | | 200, posición inicial y lista de jugadas |
| `POST /games/{id}/moves` | `{"from": "e2", "to": "e4"}` | 201, estado de la partida |
| `POST /games/{id}/resignation` | | 200, estado de la partida |

Ejemplo del estado de una partida, con la lista de jugadas recortada:

```json
{
  "id": "017e0a6a-ab01-432a-bf73-d503e7a24be4",
  "white": "Ana",
  "black": "Luis",
  "position": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b - - 0 1",
  "turn": "BLACK",
  "check": false,
  "status": "IN_PROGRESS",
  "result": null,
  "reason": null,
  "lastMove": {"from": "e2", "to": "e4"},
  "legalMoves": [{"from": "e7", "to": "e5"}]
}
```

Las posiciones se envían en notación FEN. `legalMoves` sirve para que la página marque los destinos sin tener que conocer las reglas.

### Errores

Todos tienen la misma forma: `{"error": "ILLEGAL_MOVE", "message": "La jugada e7-e2 no es válida"}`.

| Estado | Códigos |
|---|---|
| 400 | `INVALID_REQUEST`: faltan datos o no son correctos |
| 401 | `UNKNOWN_USER` |
| 403 | `NOT_A_PLAYER` |
| 404 | `ROOM_NOT_FOUND`, `GAME_NOT_FOUND` |
| 409 | `ROOM_FULL`, `ALREADY_IN_ROOM`, `NOT_YOUR_TURN`, `GAME_FINISHED` |
| 422 | `ILLEGAL_MOVE` |
| 500 | `INTERNAL_ERROR` |

### Avisos por WebSocket

La página se conecta a `/rooms/{code}/events?userId=...`. Solo se admite a los jugadores de la sala. Cada mensaje es `{"type", "data"}`:

| Tipo | Cuándo se envía | Datos |
|---|---|---|
| `PLAYER_JOINED` | Entra el segundo jugador | La sala |
| `GAME_UPDATED` | Hay una jugada o un abandono | El estado de la partida |
| `PLAYER_CONNECTION` | El rival se conecta o se desconecta | `{"connected"}` |

Si se corta la conexión, la página lo indica, vuelve a intentarlo cada dos segundos y al recuperarla pide el estado actual.

## Modelo de datos

La base de datos es un fichero SQLite. Las tablas están en `backend/src/main/resources/schema.sql` y se crean al arrancar.

| Tabla | Contenido |
|---|---|
| `users` | Identificador y nombre |
| `rooms` | Código, creador, invitado, estado, posición inicial y partida |
| `games` | Jugadores, posición inicial, estado, resultado, motivo y fechas de inicio y fin |
| `moves` | Partida, número de jugada, casilla de origen, casilla de destino y fecha |

- Una sala pasa por `WAITING`, `PLAYING` y `CLOSED`.
- Una partida está `IN_PROGRESS` o `FINISHED`. El resultado es `WHITE_WINS`, `BLACK_WINS` o `DRAW`, y el motivo `CHECKMATE`, `STALEMATE` o `RESIGNATION`.

No se guarda la posición de cada jugada. Se obtiene repitiendo las jugadas desde la posición inicial, así no puede haber dos datos que se contradigan.

## Reglas de ajedrez

El backend valida cada jugada, la página no decide nada.

| Regla | Incluida |
|---|---|
| Movimiento y captura de todas las piezas | Sí |
| Turnos | Sí |
| No poder dejar al propio rey en jaque | Sí |
| Jaque, jaque mate y rey ahogado | Sí |
| Promoción del peón | Sí, siempre a dama |
| Abandono | Sí |
| Enroque | No |
| Captura al paso | No |
| Tablas por acuerdo, repetición, 50 movimientos o falta de piezas | No |

## Idea propia

Cualquier partida guardada se puede **retomar desde una de sus jugadas**. Al repasarla en el histórico, el botón "Jugar desde aquí" crea una sala nueva que empieza en la posición que se está viendo.

Me pareció que encajaba porque da utilidad al histórico: además de mirar una partida, se puede volver al momento en que se torció y probar otra jugada con alguien. La partida original no se modifica.

También sirvió para comprobar el diseño. Una sala ya guardaba su posición inicial, así que bastó con añadir una forma de crearla a partir de otra partida. Las reglas y las tablas no cambiaron.

## Verificación

### Pruebas automáticas

Se ejecutan con `.\mvnw.cmd test`. Son 11, en tres clases:

| Clase | Qué comprueba |
|---|---|
| `RulesTest` | Las reglas del ajedrez |
| `RoomsAndGamesTest` | Los casos de uso, con repositorios en memoria en lugar de SQLite |
| `SqliteStorageTest` | Que una partida guardada se recupera igual de la base de datos |

### Comprobaciones a mano

Hechas el 28 de diciembre de 2026 en Windows 11 con dos pestañas del navegador. La compilación y el arranque se probaron con el repositorio recién clonado.

| Comprobación | Resultado |
|---|---|
| Compilar y arrancar los dos programas | Compila, pasan las pruebas y la página conecta con el servidor |
| Ana crea una sala y Luis entra desde la lista | La partida empieza en las dos pestañas |
| Jugar varios movimientos | Cada jugada aparece en la otra pestaña sin recargar |
| Mover la torre de a1 a a5 con su peón delante | 422: `La jugada a1-a5 no es válida` |
| Pedir una partida que no existe | 404: `No existe la partida no-existe` |
| Entrar en una sala que no existe | 404: `No existe la sala XXXXX` |
| Registrarse sin nombre | 400: `El nombre debe tener entre 1 y 20 caracteres` |
| Un jugador sale de la página | El otro ve que su rival está desconectado, y el aviso desaparece cuando vuelve |
| Reiniciar el backend a mitad de partida | La página se reconecta sola y la partida continúa donde estaba |
| Dar jaque mate y abandonar | Cada jugador ve si ha ganado o perdido y por qué |
| Consultar el histórico y repasar una partida | Aparecen las jugadas en orden y la posición de cada una |
| Jugar desde la quinta jugada de una partida guardada | La sala nueva empieza en esa posición y la partida original sigue igual |
| Abrir la página con `?demo` y el backend apagado | Se puede seguir la partida preparada |

## Límites conocidos

- Faltan las reglas marcadas con "No" en la tabla anterior, y no hay reloj.
- No hay contraseñas. El identificador de usuario no se enseña a los demás, pero no equivale a una autenticación real.
- Las jugadas se procesan de una en una en todo el servidor. Es sencillo y evita que dos peticiones se pisen, pero no está pensado para muchas partidas a la vez.
- Las salas que nadie usa se quedan en la lista, no caducan.
- Quien crea la sala lleva siempre las blancas, también al retomar una partida.
