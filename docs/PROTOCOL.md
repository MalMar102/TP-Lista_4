# Protokół komunikacji klient-serwer (propozycja)

Komunikacja tekstowa, jedna wiadomość = jedna linia zakończona `\n`.
Plansza (wielolinijkowa) jest wysyłana jako blok zakończony linią `END`.

## Klient -> serwer
| Wiadomość | Znaczenie |
|-----------|-----------|
| `MOVE A3-B4` | ruch gracza |

## Serwer -> klient
| Wiadomość | Znaczenie |
|-----------|-----------|
| `WELCOME WHITE` / `WELCOME BLACK` | przypisanie koloru po dołączeniu |
| `WAITING` | czekanie na drugiego gracza |
| `START` | obaj gracze połączeni, gra rusza |
| `BOARD` + linie planszy + `END` | aktualny stan planszy |
| `TURN WHITE` / `TURN BLACK` | czyja kolej |
| `OK` | ruch przyjęty |
| `ERROR NOT_YOUR_TURN` / `ERROR INVALID_MOVE` / `ERROR GAME_OVER` | ruch odrzucony (nazwa = `MoveResult`) |
| `ERROR BAD_FORMAT` | wiadomość nieparsowalna (np. zły zapis ruchu) |
| `GAMEOVER WHITE` / `GAMEOVER BLACK` | koniec gry, zwycięzca |

## Przebieg
1. Klient łączy się. Serwer odpowiada `WELCOME <kolor>`, a pierwszemu graczowi także `WAITING`.
2. Po dołączeniu drugiego gracza serwer wysyła obu `START`, `BOARD...END`, `TURN WHITE`.
3. Gracz wysyła `MOVE A3-B4`. Serwer wywołuje `CheckersFacade.makeMove`.
   - wynik `OK`: obaj dostają `BOARD...END` i `TURN <kolor>` (po końcu gry `GAMEOVER <kolor>`),
   - inny wynik: tylko nadawca dostaje `ERROR <wynik>`.