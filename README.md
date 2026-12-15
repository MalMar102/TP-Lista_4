# TP-Lista_4: Warcaby (klient-serwer)

Projekt na laboratorium z Technologii programowania (Lista 4). System do gry w warcaby klasyczne 8x8 w architekturze klient-serwer (gniazda TCP), z konsolowym interfejsem użytkownika. To iteracja 1 z 3.

## Zakres iteracji 1

- Architektura klient-serwer, weryfikacja ruchów po stronie serwera.
- Dołączanie dwóch graczy do jednej gry (pierwszy dostaje białe, drugi czarne).
- Wpisywanie ruchów w konsoli (np. `A3-B4`), weryfikacja przez serwer i rozsyłanie stanu planszy do obu klientów.
- Zasady 1-4: rozstawienie początkowe, naprzemienne tury, ruch pionka do przodu, bicie pojedyncze (bez przymusu bicia).

## Wymagania

- Java 17 lub nowsza
- Maven 3.6 lub nowszy

## Budowanie i testy

```bash
mvn test
```

## Uruchomienie

Najpierw kompilacja:

```bash
mvn compile
```

Serwer (domyślnie port 5555):

```bash
java -cp target/classes com.checkers.server.ServerMain [port]
```

Dwóch klientów, każdy w osobnym terminalu (domyślnie `localhost` i port 5555):

```bash
java -cp target/classes com.checkers.client.ClientMain [host] [port]
```

Pierwszy klient gra białymi i czeka na przeciwnika. Po dołączeniu drugiego gra startuje, a obaj gracze dostają planszę i informację, czyja jest tura. Ruch wpisujemy jako pole początkowe i docelowe, np. `A3-B4` (wielkość liter nie ma znaczenia). Komenda `quit` kończy klienta.

Kolejni klienci łączą się w pary: trzeci i czwarty tworzą drugą, niezależną grę.

### Status silnika

`ServerMain` tworzy sesje z `MockCheckersFacade`. Do czasu podłączenia silnika zasad serwer akceptuje każdy poprawnie zapisany ruch gracza, którego jest tura, a plansza to napis `[MOCK BOARD]`. Podmiana na prawdziwy silnik to jedna linia w `ServerMain`:

```java
new GameServer(port, () -> new CheckersEngine(new StandardBoardFactory()));
```

## Architektura

```
com.checkers
├── model      Board, Field, Piece, PieceColor, Position, Move
├── engine     CheckersEngine, MoveValidator, GameStatusChecker, BoardRenderer
├── patterns   BoardFactory, StandardBoardFactory, TurnState (White/Black)
├── api        CheckersFacade, MoveResult, MockCheckersFacade
├── network    Protocol, MoveParser
├── server     ServerMain, GameServer, ClientHandler, GameSession, GameObserver
└── client     ClientMain, GameClient, ConsoleUI
```

Serwer zna tylko interfejs `CheckersFacade`, więc w kolejnych iteracjach GUI, bot i baza danych mogą korzystać z tego samego wejścia bez zmian w logice planszy.

Użyte wzorce (uzasadnienia w [docs/DECISIONS.md](docs/DECISIONS.md)):

- **Facade**: `CheckersFacade` jako jedyne wejście do logiki gry.
- **Factory Method**: `BoardFactory` tworzy planszę początkową.
- **State**: `TurnState` modeluje kolejność tur.
- **Observer**: `GameSession` rozsyła wiadomości do `GameObserver` (implementuje go `ClientHandler`).
- **Strategy**: każda reguła ruchu (`MoveRule`) to osobna klasa, a `MoveValidator` je składa. Damki i przymus bicia dojdą jako nowe reguły.
- **Thread safety**: metody `CheckersEngine` są `synchronized`, bo serwer obsługuje każdego gracza w osobnym wątku.

Diagramy UML (PlantUML) w `docs/uml/`:

- `model-facade.puml`: model i fasada
- `network-classes.puml`: klasy warstwy sieciowej
- `network-sequence.puml`: sekwencja wysłania ruchu i rozesłania stanu

## Protokół

Tekstowy, jedna wiadomość to jedna linia (UTF-8): komenda, spacja, argument. Znaki nowej linii w planszy są zapisywane jako `\n` (a ukośnik jako `\\`).

Klient wysyła:

| Wiadomość | Znaczenie |
|-----------|-----------|
| `MOVE A3-B4` | próba wykonania ruchu |

Serwer odpowiada:

| Wiadomość | Do kogo | Znaczenie |
|-----------|---------|-----------|
| `ROLE WHITE` / `ROLE BLACK` | dołączający | przydzielony kolor |
| `WAIT` | pierwszy gracz | oczekiwanie na przeciwnika |
| `START` | obaj | gra się rozpoczęła |
| `BOARD <plansza>` | obaj | aktualny stan planszy |
| `TURN WHITE` / `TURN BLACK` | obaj | czyja jest tura |
| `MOVED WHITE A3-B4` | obaj | zaakceptowany ruch |
| `REJECTED <powód>` | nadawca ruchu | ruch odrzucony |
| `GAMEOVER WHITE` / `BLACK` / `NONE` | obaj | koniec gry i zwycięzca |
| `OPPONENT_LEFT` | pozostały gracz | przeciwnik się rozłączył |

Powody odrzucenia: `NOT_YOUR_TURN`, `INVALID_MOVE`, `GAME_OVER` (z `MoveResult`) oraz `BAD_FORMAT`, `UNKNOWN_COMMAND`, `WAITING_FOR_OPPONENT`, `SESSION_UNAVAILABLE`.

## Testy

JUnit 5, uruchamiane przez `mvn test`:

- `MoveParserTest`: poprawne i błędne zapisy ruchu
- `ProtocolTest`: składanie i rozbijanie wiadomości, kodowanie planszy
- `GameSessionTest`: przydział kolorów, rozsyłanie, odrzucanie ruchów, koniec gry, rozłączenie
- `GameServerTest`: test integracyjny serwera z prawdziwymi gniazdami na `localhost`
- `ConsoleUITest`: obsługa wejścia i komunikatów w konsoli
- testy modelu (`BoardTest`, `MoveTest`, `PositionTest`, `StandardBoardFactoryTest`)
