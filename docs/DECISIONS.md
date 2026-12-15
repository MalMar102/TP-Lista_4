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