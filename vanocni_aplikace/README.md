# 🎁 Chyť dárky

Vánoční hra pro Android. Pytel dole na obrazovce chytá padající dárky a vyhýbá se uhlí.
Aplikace podporuje **více hráčů**: každý má vlastní profil (jméno a avatar) a vlastní výsledky
v žebříčku.

Školní projekt z předmětu Programování mobilních aplikací (Android Studio, Kotlin, XML layouty).

## Ukázky

| Menu | Hráči | Hra |
|---|---|---|
| ![Menu](docs/screenshots/menu.png) | ![Hráči](docs/screenshots/players.png) | ![Hra](docs/screenshots/game.png) |

| Konec hry | Žebříček | Profil |
|---|---|---|
| ![Konec hry](docs/screenshots/game_over.png) | ![Žebříček](docs/screenshots/leaderboard.png) | ![Profil](docs/screenshots/profile.png) |

## Jak se hraje

- Prstem posouváš pytel doleva a doprava.
- **Dárek** chycený do pytle: **+1 bod**. Zmeškaný dárek nic netrestá.
- **Uhlí** chycené do pytle: **−1 život** (telefon krátce zavibruje). Životy jsou 3.
- S rostoucím skóre hra **zrychluje** (bez horního limitu, po skóre 40 pomaleji)
  a uhlí padá **častěji** (z 30 % až na 45 %).
- Po ztrátě posledního života se výsledek uloží k aktivnímu hráči a zobrazí se obrazovka Konec hry
  s jeho rekordem.

## Použité principy z předmětu

| Princip | Kde v aplikaci |
|---|---|
| **Navigace** (Navigation Component) | 7 obrazovek v jednom grafu, předávání argumentů do obrazovky Konec hry |
| **DataStore** | pamatuje si, který hráč je právě aktivní (zůstane i po zavření aplikace) |
| **Databáze Room** | tabulky `players` a `scores`, cizí klíč s kaskádovým mazáním, JOIN pro žebříček |
| **CRUD** | nad hráči všechny čtyři operace, nad výsledky vytvoření a čtení |
| **RecyclerView** | seznam hráčů a žebříček |
| **Korutiny a Flow** | práce s databází mimo hlavní vlákno, seznamy se samy obnovují při změně dat |
| **Vlastní kreslení** | herní plocha `GameView` (Canvas, herní smyčka přes Choreographer) |

### CRUD podrobně

| | Hráči | Výsledky |
|---|---|---|
| **Create** | formulář Nový hráč | automaticky po skončení hry |
| **Read** | seznam hráčů | žebříček |
| **Update** | úprava jména a avataru (✏️) | není (výsledek hry se nemá dodatečně měnit) |
| **Delete** | smazání s potvrzením (🗑) | jen kaskádou při smazání hráče |

## Struktura projektu

```
app/src/main/
├── java/com/example/vanocni_aplikace/
│   ├── MainActivity.kt          vstupní bod aplikace, hostí navigaci (NavHostFragment)
│   ├── Insets.kt                pomocná funkce: odsazení obsahu od stavové a navigační lišty
│   │
│   ├── MenuFragment.kt          hlavní menu, štítek aktivního hráče
│   ├── PlayersFragment.kt       seznam hráčů: výběr, úprava, mazání
│   ├── PlayerAdapter.kt         adapter RecyclerView pro seznam hráčů
│   ├── ProfileFragment.kt       formulář hráče (nový i úprava)
│   ├── GameFragment.kt          obrazovka hry, uložení výsledku po konci hry
│   ├── GameView.kt              samotná hra: kreslení, pohyb, kolize, skóre, životy
│   ├── GameOverFragment.kt      výsledek hry a rekord hráče
│   ├── LeaderboardFragment.kt   žebříček
│   ├── ScoreAdapter.kt          adapter RecyclerView pro žebříček
│   │
│   └── data/
│       ├── Entities.kt          tabulky PlayerEntity a ScoreEntity
│       ├── PlayerDao.kt         dotazy nad hráči (insert, update, delete, výpisy)
│       ├── ScoreDao.kt          dotazy nad výsledky (uložení, rekord, žebříček s JOINem)
│       ├── ScoreWithPlayer.kt   řádek žebříčku: výsledek + jméno a avatar hráče
│       ├── AppDatabase.kt       databáze Room (singleton)
│       └── ProfileRepository.kt DataStore: id aktivního hráče
│
└── res/
    ├── layout/                  vzhled obrazovek (fragment_*.xml) a řádků seznamů (item_*.xml)
    ├── navigation/nav_graph.xml mapa obrazovek a přechodů mezi nimi
    ├── drawable/                obrázky (bag, gift, coal) a pozadí (bg_*.xml)
    └── values/                  texty (strings.xml) a barvy (colors.xml)
```

### K čemu slouží důležité soubory

| Soubor | Co dělá |
|---|---|
| `MainActivity.kt` | Vstupní bod aplikace (spouštěcí Activity v manifestu). Je jediná a nese `NavHostFragment`, do kterého navigace vkládá jednotlivé obrazovky. Nastavuje také zobrazení od okraje k okraji. |
| `GameView.kt` | Srdce hry. Každý snímek posune padající předměty, zkontroluje, jestli je pytel chytil, a vše překreslí. Počítá skóre, životy a obtížnost. |
| `GameFragment.kt` | Spouští a zastavuje hru podle toho, jestli je obrazovka vidět. Po konci hry uloží výsledek do databáze a otevře obrazovku Konec hry. |
| `nav_graph.xml` | Seznam všech obrazovek a povolených přechodů. Přechod ze hry na Konec hry vyhodí hru ze zásobníku, takže tlačítko Zpět nevrací do skončené hry. |
| `AppDatabase.kt` | Vstupní bod do databáze Room. Existuje jediná instance pro celou aplikaci. |
| `Entities.kt` | Popis tabulek. `scores.playerId` odkazuje na `players.id` a při smazání hráče se smažou i jeho výsledky. |
| `ProfileRepository.kt` | Jediná věc uložená v DataStore: id aktivního hráče. Jméno a avatar jsou v databázi. |
| `ScoreDao.kt` | Dotaz `getLeaderboard()` spojí výsledky s hráči (JOIN) a vrátí je seřazené podle skóre. |

## Jak to spolu funguje

```
Menu ──► Hráči ──► Profil (nový / úprava hráče)
  │         │
  │         └─ klepnutí na hráče = nastaví aktivního (DataStore)
  │
  ├──► Hra ──► Konec hry ──► Hrát znovu / Menu
  │              (výsledek se uloží do Room k aktivnímu hráči)
  │
  └──► Žebříček (čte výsledky z Room)
```

- **Aktivní hráč** je uložený v DataStore (jen jeho id). Údaje o hráči jsou v Room.
- **Výsledek hry** se po jejím konci uloží do tabulky `scores` k aktivnímu hráči.
- **Seznamy** (hráči, žebříček) dostávají data jako `Flow`, takže se po každé změně v databázi
  samy překreslí bez ručního obnovování.

## Ukládání dat

Aplikace ukládá vše **lokálně v telefonu**, nepotřebuje internet ani účet. Data zůstávají po
zavření aplikace, zmizí až s jejím odinstalováním. Používají se dvě úložiště, každé na jiný druh dat:

| Úložiště | Co v něm je | Proč právě ono |
|---|---|---|
| **Room** (databáze `vanoce.db`) | hráči a výsledky her | jsou to seznamy záznamů, kterých přibývá a které se čtou, upravují a mažou |
| **DataStore** | id právě aktivního hráče | je to jedna jednoduchá hodnota, nastavení aplikace |

### Tabulky v databázi

**`players`** (hráči)

| Sloupec | Význam |
|---|---|
| `id` | jedinečné číslo hráče, přidělí ho databáze |
| `name` | jméno |
| `avatar` | vybrané emoji |

**`scores`** (výsledky her)

| Sloupec | Význam |
|---|---|
| `id` | jedinečné číslo výsledku |
| `playerId` | odkaz na hráče (`players.id`) |
| `score` | počet bodů |
| `date` | čas, kdy hra skončila |

Tabulky jsou propojené: každý výsledek patří jednomu hráči. Když se hráč smaže, jeho výsledky se
smažou s ním (kaskádové mazání), takže v databázi nezůstanou výsledky bez majitele. Žebříček
spojuje obě tabulky dotazem s `JOIN`, aby u skóre bylo vidět i jméno a avatar.

### Jak se k datům přistupuje

- Do databáze se nesahá přímo. Všechny dotazy jsou popsané v rozhraních `PlayerDao` a `ScoreDao`
  a Room z nich sám vytvoří kód.
- Databáze se čte a zapisuje **mimo hlavní vlákno** (korutiny), aby se aplikace nezasekla.
- Seznamy se čtou jako `Flow`: když se data v databázi změní, obrazovka se sama překreslí.
- Aktivní hráč se při změně uloží do DataStore a při dalším spuštění se načte zpět, takže aplikace
  pokračuje tam, kde skončila.

## Použité nástroje

- Kotlin, XML layouty, fragmenty, Navigation Component, Room, DataStore, RecyclerView
- Android Studio
- AI asistent (Claude) pro návrh postupu a vysvětlení kódu; kód je okomentovaný a vím, jak funguje
- Obrázky pytle, dárku a uhlí vygenerované v Gemini a upravené (ořez, velikost)

## Autor

Jakub Hofman
