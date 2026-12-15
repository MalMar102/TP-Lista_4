# Decyzje projektowe

## Facade (CheckersFacade)
Serwer sieciowy zna tylko interfejs fasady, nie klasy silnika. Dzięki temu
sieć i silnik powstawały równolegle (MockCheckersFacade), a w kolejnych
iteracjach GUI i bot użyją tego samego wejścia.

## Factory Method (BoardFactory)
Tworzenie planszy jest oddzielone od silnika. Inne ustawienia początkowe
(np. do testów) to nowa podklasa, bez zmian w CheckersEngine.

## State (TurnState)
Kolejność tur jest obiektem, a nie flagą boolean. Zmiana tury to
`turnState = turnState.nextTurn()`.

## MoveResult zamiast boolean
Klient dostaje powód odrzucenia ruchu (zła tura, zły ruch, koniec gry).

## Współrzędne
`A1` = (row 0, col 0). Pole ciemne, gdy (row + col) % 2 == 0.
Parsowanie i zapis notacji są w Position, dzięki czemu parser i silnik
korzystają z jednego miejsca.

## Strategy (MoveRule)
Każda reguła ruchu to osobna klasa z interfejsem MoveRule (OwnPieceRule,
TargetEmptyDarkRule, ForwardStepRule, SingleCaptureRule). MoveValidator tylko
składa je w listy: wszystkie reguły podstawowe muszą być spełnione ORAZ
przynajmniej jedna reguła ruchu. W iteracji 2 damki i przymus bicia dojdą jako
nowe klasy reguł, bez zmian w istniejących (zasada otwarte-zamknięte).

## Single Responsibility
Silnik (CheckersEngine) tylko koordynuje. Reguły są w MoveValidator,
rysowanie w BoardRenderer, warunki wygranej w GameStatusChecker. Dzięki temu
każdą część testujemy osobno.

## Kierunek ruchu w PieceColor
Biały porusza się w stronę rosnącego rzędu (+1), czarny malejącego (-1).
Kierunek jest właściwością koloru, więc reguły nie mają ifów "jeśli biały".

## Testy z własną planszą
Testy silnika korzystają z anonimowej podklasy BoardFactory (Factory Method),
żeby ustawić dowolną pozycję bez rozgrywania całej partii.

## Synchronizacja silnika
Serwer obsługuje każdego gracza w osobnym wątku, a silnik jest jeden. Metody
CheckersEngine są synchronized, więc każdy ruch (walidacja, zbicie, przesunięcie,
zmiana tury) jest atomowy. Bez tego dwa jednoczesne ruchy mogłyby oba przejść
walidację dla tej samej tury. Blokada jest w silniku, a nie w serwerze, żeby
każdy klient fasady (serwer, w przyszłości bot) był bezpieczny bez dodatkowej pracy.

## Protokół tekstowy
Komunikacja klient-serwer to proste linie tekstu (sekcja Protokół w README). Wyniki
błędów używają nazw z MoveResult, więc serwer tylko przekazuje wynik fasady
i nie tłumaczy go na własne kody.
## Observer (GameObserver)
GameSession nie zna gniazd. Rozsyła wiadomości do obiektów GameObserver,
a ClientHandler jest jednym z nich. Sesję można więc testować na zwykłych
listach napisów, a w kolejnych iteracjach doda się innych obserwatorów
(bot, GUI, zapis do bazy) bez zmian w sesji.

## Weryfikacja ruchów po stronie serwera
Klient parsuje wpisany ruch tylko po to, by od razu pokazać literówkę.
Serwer parsuje go jeszcze raz i to on decyduje o poprawności, przez
CheckersFacade. Klient nigdy nie zna zasad gry.

## MoveParser w pakiecie network
Parser jest potrzebny i klientowi, i serwerowi, więc leży we wspólnym
pakiecie. Sam zapis pól (A3) rozpoznaje Position.fromNotation, parser
tylko dzieli tekst na dwa pola.

## Protokół tekstowy liniowy
Jedna wiadomość to jedna linia: komenda i opcjonalny argument. Plansza
jest wieloliniowa, więc przy wysyłaniu znaki nowej linii zamieniane są na
`\n` (Protocol.escape). Dzięki temu protokół da się czytać i testować
zwykłym telnetem, a BufferedReader.readLine() wystarcza po obu stronach.

## Parowanie graczy
GameServer trzyma bieżącą sesję i dosadza do niej kolejnych graczy.
Gdy sesja jest pełna albo zamknięta, tworzy nową z nową fasadą (przez
Supplier). Trzeci i czwarty klient grają więc w osobnej grze. Sesja
zamyka się, gdy któryś gracz wyjdzie, a drugi dostaje OPPONENT_LEFT.

## Silnik podłączony w ServerMain
GameServer dostaje Supplier fasady, a ServerMain przekazuje
`() -> new CheckersEngine(new StandardBoardFactory())`. Każda para graczy
ma więc własny silnik. MockCheckersFacade zostaje do testów sieci.