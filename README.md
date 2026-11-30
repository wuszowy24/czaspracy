# Czas Pracy

Aplikacja na Androida do liczenia czasu pracy:

- **jeden przycisk bez „zakończ pracę"**: pierwsze pokazanie kodu QR w ciągu dnia uruchamia licznik, drugie kończy pracę i zapisuje wpis. Telefon nie widzi, że tablet zeskanował kod, więc liczy się chwila pokazania kodu. Pomyłkę cofniesz przyciskiem „Cofnij" na ekranie z kodem,
- **zegar w pierścieniu z ogniem**: pierścień wypełnia się do normy, a wokół niego płoną płomienie. Im dłużej pracujesz, tym mocniej: Tli się, Rozgrzewka, Rozpędzony, W ogniu, Biały żar (po normie, ogień robi się niebieski) i Płonie na maksa,
- **własne tło**: przycisk „Tło" w nagłówku. Do wyboru Żar, Węgiel, Zachód, Lawa (animowana), Noc albo Twoje zdjęcie z regulowanym przyciemnieniem. Iskry w tle są opcjonalne,
- **licznik** działa też po zamknięciu aplikacji,
- **miejsce na Twój kod QR**: dodajesz zdjęcie lub zrzut kodu, a po dotknięciu pokazuje się na pełnym ekranie z maksymalną jasnością (do zeskanowania na tablecie),
- **tabela godzin**: dzień, start, koniec, czas oraz podsumowanie dnia, tygodnia i miesiąca (strzałkami przełączasz miesiące),
- **urlop**: przycisk „Dodaj urlop" przyjmuje datę od-do. Każdy dzień roboczy urlopu liczy się jako pełna norma (domyślnie 8 godzin), a weekendy i polskie święta są pomijane,
- **nadgodziny i braki**: bilans miesiąca to przepracowane godziny plus urlop minus norma. Norma to dni robocze razy 8 godzin, bez świąt. W bieżącym miesiącu liczy się do wczoraj, a dzisiejszy dzień dochodzi po zakończeniu pracy. Pokazuje też, ile brakuje do normy całego miesiąca,
- normę dzienną i to, czy święta są wolne, zmienisz przyciskiem „zmień" przy normie,
- dotknięcie wiersza pozwala poprawić godziny lub urlop albo je usunąć, a przycisk „Dodaj wpis ręcznie" uzupełnia zapomniany dzień.

Dane zapisują się tylko w telefonie. Po odinstalowaniu aplikacji znikają.

## Jak dostać plik APK (przez GitHub)

1. Utwórz nowe repozytorium na GitHubie i wrzuć do niego całą zawartość tego folderu (razem z ukrytym folderem `.github`).
2. Wejdź w zakładkę **Actions**. Workflow „Zbuduj APK" uruchomi się sam po wrzuceniu plików na gałąź `main` lub `master`. Możesz go też odpalić ręcznie przyciskiem **Run workflow**.
3. Po 3-5 minutach otwórz zakończone uruchomienie i na dole, w sekcji **Artifacts**, pobierz `CzasPracy-apk`. W środku jest `app-debug.apk`.
4. Przenieś plik na telefon i go otwórz. Android poprosi o zgodę na instalację z nieznanego źródła, bo aplikacja nie jest w Sklepie Play.

## Budowanie lokalnie (opcjonalnie)

Potrzebne: JDK 17, Android SDK i Gradle 8.9.

```
gradle assembleDebug
```

Gotowy plik: `app/build/outputs/apk/debug/app-debug.apk`.

## Gdzie co jest

- `app/src/main/assets/index.html`: cały wygląd i logika aplikacji
- `app/src/main/java/com/czaspracy/app/MainActivity.java`: okno aplikacji (WebView), wybór obrazu QR, jasność ekranu
- `.github/workflows/build-apk.yml`: automatyczne budowanie APK
