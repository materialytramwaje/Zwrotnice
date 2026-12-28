# Zwrotnice — Warszawa

Aplikacja dla motorniczych warszawskich tramwajów: GPS, sygnały zwrotnic (lewo / prosto / prawo)
i poprawki społeczności. Działa w przeglądarce (GitHub Pages) jako statyczna strona.

## Pliki

| Plik | Rola |
| --- | --- |
| `index.html` | cała aplikacja (dane tras w linii `const T=` — nie ruszać tej linii) |
| `auth.html` | pomocnicza strona logowania Google dla aplikacji APK (otwierana w przeglądarce) |
| `firebase-config.js` | konfiguracja projektu Firebase (uzupełnij po założeniu projektu) |
| `firestore.rules` | reguły bezpieczeństwa Firestore (wklej do konsoli Firebase) |
| `poprawki.json` | stary, statyczny plik poprawek — nadal wczytywany i eksportowany |

## Funkcje (stan obecny)

- 26 linii, 65 tras, GPS (dopasowanie do trasy), sygnał lewo/prosto/prawo, głos (jeden komunikat na zwrotnicę, do 150 m przed nią; sygnał następnej zwrotnicy pojawia się od 150 m; PROSTO po PROSTO jest pomijane).
- **Stały ciemny motyw** jest włączony domyślnie w aplikacji i stronie logowania (ciemne tło zmniejsza pobór energii na ekranach OLED/AMOLED).
- Pętle na końcach tras: łączniki z OSM (osobna linia `const LACZNIKI=` po `const T=`, której nie ruszamy) domykają obieg w obie strony w 19 wariantach (m.in. linia 6, 2, 3, 9, 15–17, 19, 22–25, 27, 28, 31, 33). Łącznik jest dokładany tylko do pierwszego kierunku wariantu, więc GPS nie myli go z torem powrotnym.
- **Pamięć kierunku jazdy** (`localStorage.zkier`): wybrany kierunek wariantu jest zapamiętywany i przywracany po ponownym otwarciu aplikacji (razem z pozycją na trasie, jeśli zapis ma mniej niż 30 min). Kierunek zmienia się tylko przy wyraźnym ruchu w drugą stronę lub po przejechaniu pętli — postój i szum GPS nie odwracają trasy. Dzięki temu pętla na końcu (np. Gocławek na linii 6) jest rozpoznawana i przejazd wraca drugim kierunkiem bez „poza trasą”.
- **Cofanie zwrotnic (poprzednie kursy)** — sekcja „↩️ Cofnij zwrotnice (poprzednie kursy)”: dla każdej linii zapisywanych jest do 20 poprzednich ustawień zwrotnic (też w `localStorage`, `zhist`); można przywrócić wybrane ustawienie jednym kliknięciem (np. po przejęciu tramwaju na krańcu).
- Poprawianie kierunku zwrotnicy (lokalnie, w `localStorage`) — przyciski obok sygnału i edytor na mapie.
- Mapa ulic (OpenStreetMap) i satelita (Geoportal).
- **Edycja zwrotnic na mapie** (przycisk „✏️ Edytuj zwrotnice na mapie”):
  - podgląd zwrotnic z danych tras (niebieskie punkty) z odnogami w kolorach kierunku (czerwony = LEWO, żółty = PROSTO, zielony = PRAWO), przerywana linia = dojazd,
  - zmiana kierunku odnogi przyciskami LEWO / PROSTO / PRAWO (działa jak kliknięcie kierunku w widoku jazdy: lokalnie od razu + cichy test w społeczności, jeśli jesteś zalogowany na postoju),
   - **zwrotnice dodatkowe** (pomara?czowe punkty) ? automatyczny kierunek dojazdu z kierunku jazdy toru OSM; odnogi mo?na dodawa? z geometrii OSM, a r?czna korekta to ?? 180??.
  - punkt można przeciągnąć, aby poprawić położenie,
  - **linie torowe z OpenStreetMap** (fioletowe; pobierane przez Overpass API — przycisk „🔄 Pobierz / odśwież linie OSM z widoku”, bufor w `localStorage.zosm` na 7 dni, przy przeciążonym serwerze zapasowy `overpass.kumi.systems`):
    - „➕ Dodaj zwrotnicę” przyciąga punkt do najbliższej linii torowej (do 18 m) i bierze z niej kierunek dojazdu,
    - „🎯 Kliknij skąd nadjeżdża (dojazd)” — klikasz linię OSM z tyłu zwrotnicy; dojazd ustawia się wzdłuż tej linii (kierunek jazdy w stronę zwrotnicy), a kierunki odnóg są przeliczane,
    - „➕ Dodaj odnogę z linii OSM” — klikasz linię OSM, w którą odchodzi dalszy tor (dalszy kierunek); odnoga dostaje rzeczywisty kształt tej linii (do ok. 230 m, maks. 40 punktów), a LEWO/PROSTO/PRAWO liczy się z geometrii toru ok. 110 m od zwrotnicy względem dojazdu; istniejąca odnoga o tym samym kierunku jest zastępowana nową,
    - gdy w pobliżu kliknięcia nie ma linii OSM, edytor działa jak dawniej (prosta odnoga w stronę kliknięcia),
     - kierunek dojazdu jest automatycznie wyznaczany z OSM (tak?e z `oneway`); klikni?cie toru dojazdowego podczas dodawania odnogi ustawia dojazd zamiast tworzy? odnog?; dost?pne jest ??? Przyci?gnij do linii OSM?.
    - linie OSM wymagają internetu; bez nich (lub offline) edytor i zapisane zwrotnice działają dalej,
  - zwrotnica dodatkowa jest automatycznie wpinana w trasę, gdy trasa przechodzi w tym samym kierunku w promieniu 25 m i nie ma tam już własnej zwrotnicy (do 70° różnicy azymutu); dostaje identyfikator `x…`,
   - po zalogowaniu uprawniony u?ytkownik zapisuje dodatki we wsp?lnej kolekcji `zwrotniceDodatkowe`; widz? je wszyscy zalogowani. Dodatki lokalne mo?na opublikowa? przyciskiem ??? Opublikuj dla wszystkich?.
   - niebieskie zwrotnice bazowe mo?na wsp?lnie przesuwa?, zmienia? ich dojazd i odnogi oraz usuwa? jako administrator albo u?ytkownik z `punkty >= 5`; zmiany s? w `zwrotniceBazowe`.
- **Społeczność (Firebase, plan Spark) — „cichy test” bez widocznego głosowania:**
  - logowanie przez konto Google (bez haseł w naszej aplikacji),
  - na postoju klikasz inny kierunek zwrotnicy, gdy sygnał jest błędny: lokalnie od razu widzisz swoją poprawkę, a w tle (bez żadnego podglądu „trwa głosowanie”, bez listy oczekujących, bez informacji kto i co zmienia) powstaje cicha propozycja,
  - gdy inny motorniczy niezależnie wskaże ten sam kierunek, poprawka zostaje zatwierdzona i od tej chwili obowiązuje wszystkich (wczytuje się z bazy),
  - jeśli nikt nie potwierdzi, nic się nie zmienia — propozycja po 7 dniach wygasa (autor dostaje `−1 pkt` i jego lokalna poprawka znika),
  - **zaufani** autorzy (mają już co najmniej 1 zatwierdzoną zmianę i nie za dużo odrzuconych): wystarczy autor + 1 potwierdzenie (2 zgodne kliknięcia),
  - **niepewni** (nowi lub z odrzuconymi): potrzebne 2 potwierdzenia (3 zgodne kliknięcia); ich status nie jest nigdzie pokazywany,
  - **wyciszeni** (odrzucone ≥ 3): ich kliknięcia są po cichu pomijane — nic nie wysyłają i nie są liczeni; nie widzą też, że są wyciszeni,
  - jeśli ktoś wskaże inny kierunek niż testowany, to jest weto; drugie weto (inna osoba) kończy test i zaczyna nowy od kierunku tej osoby,
  - autor może wycofać swoją propozycję, klikając z powrotem kierunek bazowy (bez punktów karnych),
  - własna poprawka lokalna (`localStorage.zfix`) znika, gdy społeczność zatwierdzi ten sam kierunek; poprawka z `poprawki.json` i eksport działają jak wcześniej.

### Jak liczone są punkty, zaufanie i progi

| Zdarzenie | Skutek |
| --- | --- |
| cicha propozycja czeka (nikt nie potwierdził) | autor: nic; nikt nie widzi, że coś czeka |
| autor „zaufany” + 1 inne potwierdzenie | status `zatwierdzona`, kierunek obowiązuje wszystkich, autor `+3 pkt` |
| autor „niepewny” + 2 inne potwierdzenia | status `zatwierdzona`, kierunek obowiązuje wszystkich, autor `+3 pkt` |
| 7 dni bez wystarczającego potwierdzenia | status `odrzucona` (`wygasla`), autor `−1 pkt`, jego lokalna poprawka znika |
| autor wycofuje propozycję | bez zmian punktów |
| autor ma `≤ −3 pkt` | nie może rozpoczynać nowych zmian (nadal może potwierdzać cudze) |
| autor ma `≥ 3` odrzucone propozycje | po cichu wyciszony (nie może zgłaszać, potwierdzać ani wetować) |

Zaufanie jest ukryte w UI i wyliczane z liczników: `zaufanie = 1` gdy `zatwierdzone > 0` i `odrzucone ≤ 2 × zatwierdzone`; `zaufanie = −1` gdy `odrzucone ≥ 3`; inaczej `0`. Wyciszenie (`−1`) ustępuje, gdy bilans wróci do normy (kolejne zatwierdzenia) — ale wyciszony nie może ich sam wypracować.

Stałe są na początku sekcji „SPOŁECZNOŚĆ” w `index.html` (`POTRZ_PEWNY = 2`, `POTRZ_NIEPEWNY = 3`, `WETO_PROG = 2`, `WAZNE_MS = 7 dni`, `BLOKADA_PKT = −3`, `PKT_ZA_ZATWIERDZENIE = 3`, `PKT_ZA_ODRZUCENIE = −1`) i muszą być zgodne z `firestore.rules`.

### Kiedy kliknięcie trafia do społeczności (postój)

Prędkość jest brana z GPS (`coords.speed`), a gdy przeglądarka jej nie podaje — liczona z przemieszczenia.
Postój = prędkość poniżej `1.2 m/s` utrzymująca się co najmniej `1.5 s`. Gdy GPS jest niedostępny
lub dane są starsze niż 30 s, zmiana zapisuje się tylko lokalnie. Kliknięcie w ruchu też działa lokalnie
(od razu widzisz wybrany kierunek), ale do społeczności idzie dopiero na postoju — wtedy też pokazuje się
krótki komunikat, że zmiana lokalna została zapisana i społeczność poczeka na postój.

Własna poprawka (lokalna) działa od razu tylko na Twoim urządzeniu. Zatwierdzone poprawki społeczności
są widoczne po zalogowaniu na każdym urządzeniu.

## Konfiguracja Firebase (plan Spark — darmowy)

1. Wejdź na <https://console.firebase.google.com> → **Dodaj projekt** (np. `zwrotnice`).
   Analytics możesz wyłączyć.
2. W projekcie: **Dodaj aplikację → WWW (`</>`)** → nazwa np. `Zwrotnice` → **Zarejestruj aplikację**.
   Skopiuj obiekt `firebaseConfig`.
3. Wklej go do `firebase-config.js` (zamiast `null`). Klucz `apiKey` nie jest tajny — może być
   w publicznym repozytorium.
4. **Authentication → Rozpocznij → Sign-in method → Google → Włącz** (podaj e-mail pomocy).
   Potem **Authentication → Settings → Authorized domains → Dodaj domenę**:
   `materialytramwaje.github.io` (dla lokalnych testów `localhost` już jest na liście).
5. **Firestore Database → Utwórz bazę danych** → tryb produkcyjny → wybierz lokalizację
   (np. `europe-central2` Warszawa; lokalizacji nie można później zmienić).
6. **Firestore Database → Rules** → wklej całą zawartość `firestore.rules` → **Opublikuj**.
7. Zacommituj i wypchnij zmiany na GitHub. Wejdź na stronę, zaloguj się przez Google i sprawdź.

> Reguły można też wdrażać z konsoli: `firebase deploy --only firestore:rules` (wymaga `firebase.json`
> i `firebase use <project-id>`).

### Testy lokalne

Strona używa `fetch('poprawki.json')` i `firebase-config.js`, więc otwieraj ją przez HTTP, np.:

```powershell
python -m http.server 8080
# http://localhost:8080
```

Do testów bez prawdziwego projektu można użyć emulatorów Firebase: w `firebase-config.js` ustaw
`window.FIREBASE_EMULATORY = true` (łączy się z `127.0.0.1:9099` — Auth i `127.0.0.1:8080` — Firestore).

## Model danych Firestore

- `poprawki/{fid}` — jeden dokument na zwrotnicę (`fid` = skrót identyfikatora zwrotnicy):
  - `sid` — identyfikator zwrotnicy z `index.html`,
  - `zatwierdzony` — aktualnie obowiązujący kierunek społeczności (`LEWO`/`PROSTO`/`PRAWO`) lub `null`,
  - `status` — `oczekuje` | `zatwierdzona` | `odrzucona`,
  - `kierunek`, `autor`, `autorNazwa`, `utworzono`,
  - `poparcie` (`{ uid: true }` — autor i osoby potwierdzające ten sam kierunek), `weto` (`{ uid: true }` — osoby wskazujące inny kierunek),
  - `powod` (`zatwierdzona` | `wygasla` | `wycofana`), `rozstrzygnieto`, `rozstrzygajacy`.
- `uzytkownicy/{uid}`:
  - `nazwa`, `foto`, `punkty`, `zatwierdzone`, `odrzucone`, `zaufanie` (`1` / `0` / `−1`),
  - `rozliczone` (`{ fid: true }` — zabezpieczenie przed podwójnym naliczeniem punktów),
  - `urzdzenia` (`{ deviceId: timestamp }` — maks. 2 wpisy), `ostatnieUrzadzenie`, `usunieteUrzadzenie` (ostatnio usunięte urządzenie),
  - `ostatnia`, `utworzono`.
- `zwrotniceDodatkowe/{id}` ? wsp?lne pomara?czowe zwrotnice; geometria odn?g jest zapisywana jako p?aska tablica liczb, bo Firestore nie obs?uguje zagnie?d?onych tablic.
- `zwrotniceBazowe/{id}` ? wsp?lne nak?adki na grupy bazowych zwrotnic.

Klient zapisuje wszystko transakcjami; reguły `firestore.rules` sprawdzają m.in.:
kto może rozpocząć cichą propozycję (nie przy `≤ −3` pkt, nie wyciszony), że potwierdzić może tylko inna osoba i tylko swój wpis w `poparcie`/`weto`, że próg zależy od zaufania autora, że przy zatwierdzeniu/wygaśnięciu punkty i zaufanie autora są aktualizowane **w tej samej transakcji** (`getAfter`), raz na dokument, oraz że użytkownik nie zmieni sobie sam punktów ani zaufania (może tylko nazwę i zdjęcie).

Edycja bazowych wymaga administratora `materialytramwaje@gmail.com` z potwierdzonym adresem albo co najmniej 5 punkt?w. Po zmianie regu? wklej ca?y `firestore.rules` w konsoli Firebase i kliknij **Opublikuj**.
### Konta, urządzenia i hasła

- **Logowanie:** Google (OAuth). Nasza aplikacja nie widzi ani nie przechowuje haseł — hasło wpisujesz na stronie Google, a my dostajemy tylko identyfikator konta, nazwę i zdjęcie. Firebase Auth (produkt Google) przechowuje poświadczenia po swojej stronie (hasła, gdybyś włączył też logowanie e-mail/hasło, są hashowane z solą; my ich nie widzimy). W konsoli warto włączyć **Authentication → Settings → User actions → Email enumeration protection** i nie włączać logowania anonimowego.
- **Maksymalnie 2 urządzenia na konto — nowe wylogowuje najstarsze (miękko, bez Cloud Functions):** przy pierwszym logowaniu urządzenie generuje losowy identyfikator (`deviceId`, `localStorage.zdev`) i dopisuje się do mapy `urzdzenia` w `uzytkownicy/{uid}` (wpis = czas rejestracji). Reguły pozwalają mieć w tej mapie **najwyżej 2 wpisy**. Gdy na koncie są już 2 urządzenia, logowanie na trzecim przechodzi, a **wypada najstarsze (najwcześniej zarejestrowane)** — jego klient po aktualizacji konta wylogowuje się z komunikatem „To urządzenie zostało wylogowane, bo na koncie zalogowano się na innym urządzeniu (limit 2 urządzeń)”. Reguły pilnują, że przy pełnych slotach usuwane może być wyłącznie najstarsze urządzenie (po porównaniu czasów rejestracji) i że nie da się nadpisać istniejącego wpisu. W panelu konta widać listę „Urządzenia na koncie: N z 2” i przycisk **Usuń** przy innym urządzeniu — ręczne usunięcie też zwalnia miejsce (np. po zmianie telefonu). Ograniczenia: to zabezpieczenie miękkie — wyczyszczenie danych przeglądarki tworzy nowe urządzenie, a osoba z dostępem do konta Google może na zarejestrowanym urządzeniu usunąć inne i dodać nowe; dwa urządzenia mogą się też nawzajem „przepychać”, logując się na zmianę. Twarde powiązanie wymaga Cloud Functions (Blaze) albo zewnętrznego backendu. Gdy ktoś straci dostęp do obu zarejestrowanych urządzeń, w konsoli Firebase można wyczyścić pole `urzdzenia` w `uzytkownicy/{uid}`, a przy starych kontach sprzed tej zmiany dopisz mu pola `urzdzenia: {}`, `ostatnieUrzadzenie: null`, `usunieteUrzadzenie: null`.
- **Bezpieczeństwo bez haseł:** największą dźwignią jest to, że nie zbieramy haseł ani e-maili poza Google; w regułach pilnujemy, że nikt nie zmieni cudzych punktów, głosów ani zatwierdzeń. Ograniczenia planu Spark: brak App Check z egzekwowaniem, brak limitowania żądań po stronie serwera — dlatego warto włączyć **App Check (reCAPTCHA Enterprise / v3)** w konsoli (działa też w Spark dla Firestore/Auth) i regularnie przeglądać `uzytkownicy`/`poprawki`.

### Limity planu Spark

50 000 odczytów, 20 000 zapisów, 20 000 usunięć dziennie, 1 GiB danych. Aplikacja pobiera całą
kolekcję `poprawki` (maksymalnie ~275 dokumentów — po jednym na zwrotnicę), więc przy kilkudziesięciu
motorniczych dziennie limity są z zapasem. Brak Cloud Functions (dlatego logika i naliczanie punktów
są po stronie klienta, a reguły pilnują poprawności zapisów).

## Aplikacja Android (APK)

W katalogu `android/` jest lekki wrapper WebView (Java + `androidx.browser` do Custom Tabs),
który uruchamia `index.html` z zasobów APK i podtrzymuje nawigację w tle:

- usługa pierwszoplanowa (`LokalizacjaService`, typ `location`) z blokadą `PARTIAL_WAKE_LOCK`
  odbiera GPS z `LocationManager` i przekazuje pozycję do strony przez most `AndroidZwrotnice`
  (działa też po zminimalizowaniu aplikacji i przy zgaszonym ekranie),
- komunikaty głosowe idą do natywnego `TextToSpeech` (polski), więc grają także w tle,
- strona ładuje się z `file:///android_asset/index.html`,
- **logowanie Google w APK:** przycisk „Zaloguj przez Google” otwiera w Custom Tab (przeglądarce)
  stronę `https://materialytramwaje.github.io/Zwrotnice/auth.html`, która loguje przez Firebase
  (redirect) i wraca do aplikacji linkiem `zwrotnice://auth?idToken=...`; `MainActivity` przekazuje
  token do strony, a ona loguje się przez `signInWithCredential`. Dzięki temu logowanie działa
  mimo ograniczeń Google na OAuth w WebView. Wymaga opublikowanej strony GitHub Pages
  (razem z `auth.html`) i domeny `materialytramwaje.github.io` na liście dozwolonych w Firebase.

Zbudowanie APK (wymaga Android SDK + JDK 17+; skrypt sam znajdzie JDK z Gradle/Android Studio):

```powershell
python android/build.py
```

Skrypt przed kompilacją kopiuje aktualny `index.html`, `firebase-config.js` i `poprawki.json`
do zasobów aplikacji, a gotowy plik zapisuje jako `Zwrotnice.apk` w katalogu głównym.
Po zmianie `index.html` wystarczy ponownie uruchomić `python android/build.py`.

## Do zrobienia dalej

1. ~~Firebase: logowanie, poprawki społeczności, cichy test z zaufaniem, punkty, blokada przy −3~~ (zrobione)
2. ~~Edycja zwrotnic na mapie i własne zwrotnice dodatkowe (eksport/import JSON)~~ (zrobione)
3. Automatyczne pobieranie tras z OpenStreetMap (GitHub Actions) — skrypty do napisania.
4. Objazdy: nagranie z GPS, potwierdzanie, usuwanie po 3 zgłoszeniach „nieaktualny” lub po zgłoszeniu i przejeździe inną trasą.
5. Weryfikacja sygnałów ze schematami PDF torowisk (np. pętla P+R Al. Krakowska, linia 1 — pokazuje „w prawo”).
6. ~~Powiązanie konta z urządzeniami (maks. 2 urządzenia na konto, nowe wylogowuje najstarsze)~~ (zrobione, miękkie). Opcjonalnie: włączenie App Check.

Pomysły na później:

- automatyczne rozpoznawanie trasy z GPS (bez ręcznego wyboru linii),
- zgłaszanie zwrotnic dodatkowych do wspólnej bazy (moderacja),
- tryb offline (PWA / cache) dla wersji przeglądarkowej.
