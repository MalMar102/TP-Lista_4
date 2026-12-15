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
Komunikacja klient-serwer to proste linie tekstu (docs/PROTOCOL.md). Wyniki
błędów używają nazw z MoveResult, więc serwer tylko przekazuje wynik fasady
i nie tłumaczy go na własne kody.