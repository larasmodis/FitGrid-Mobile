# FitGrid Mobile

**Elektronsko in mobilno poslovanje (EMP) | FRI | 2026/27**

FitGrid Mobile je mobilna aplikacija za iskanje in rezerviranje športnih aktivnosti, športnih igrišč ter vodenih vadb. Uporabnikom omogoča dostop do športne ponudbe na enem mestu, ponudnikom športnih storitev pa upravljanje ponudbe, terminov in rezervacij.

Aplikacija digitalizira postopek iskanja in rezerviranja športnih storitev ter predstavlja primer elektronskega in mobilnega poslovanja.

## Funkcionalnosti

### Športniki

- Registracija in prijava v uporabniški račun.
- Brskanje po športni ponudbi v načinu za goste.
- Iskanje in filtriranje športnih aktivnosti.
- Pregled podrobnosti športnih storitev.
- Pregled razpoložljivih terminov.
- Rezerviranje športnih aktivnosti.
- Pregled lastnih rezervacij.
- Pregled, oddajanje in urejanje ocen.
- Uporabniški profil in odjava.
- Preklic lastnih rezervacij.
- Pregled nedavno ogledanih storitev.
- Pregled priljubljenih storitev.
- Razvrščanje ponudbe po ceni.
- Pregled predpomnjene ponudbe brez internetne povezave.

### Ponudniki športnih storitev

- Upravljanje športnih storitev.
- Upravljanje terminov.
- Pregled in upravljanje rezervacij.
- Evidentiranje prejema računov, plačil in simuliranih vračil.

## Tehnološki sklad

| Tehnologija | Namen |
|---|---|
| Kotlin | Programski jezik |
| Jetpack Compose | Deklarativni uporabniški vmesnik |
| Material 3 | Oblikovanje uporabniškega vmesnika |
| Android Studio | Razvojno okolje |
| ViewModel | Upravljanje stanja uporabniškega vmesnika |
| Kotlin Coroutines | Asinhrone operacije |
| Retrofit | Komunikacija z REST API-jem |
| OkHttp | Omrežna komunikacija |
| Gson | Serializacija in deserializacija JSON |
| Room | Lokalna podatkovna baza |
| DataStore | Lokalna shramba podatkov |
| Google Tink | Kriptografska zaščita podatkov |
| Azure Container Apps | Gostovanje zalednega sistema |
| Gradle | Gradnja projekta in upravljanje odvisnosti |
| Android Keystore | Varna hramba kriptografskega ključa |
| SharedPreferences | Lokalna zgodovina ogledov |
| StateFlow | Reaktivno upravljanje stanja |

## Arhitektura

Mobilna aplikacija je razvita za platformo Android in uporablja večplastno arhitekturo, ki ločuje uporabniški vmesnik, upravljanje stanja in dostop do podatkov.

```mermaid
flowchart LR
    UI[Jetpack Compose] --> VM[ViewModel]
    VM --> R[Repository]
    R --> API[Retrofit REST API]
    R --> LOCAL[(Room / DataStore)]
    API --> SERVER[FitGrid Backend - Azure]
    SERVER --> DB[(Strežniška podatkovna baza)]
```

## Zahteve za zagon

- Android Studio.
- Android SDK 37.
- Android emulator ali fizična naprava z Androidom 8.0 (API 26) ali novejšim.
- Internetna povezava za dostop do oddaljenih podatkov.

## Namestitev in zagon

1. Klonirajte repozitorij:

   ```bash
   git clone https://github.com/larasmodis/FitGrid-Mobile.git
   ```

2. Odprite mapo `FitGrid-Mobile` v Android Studiu.
3. Izvedite Gradle Sync.
4. Izberite emulator ali priključeno Android napravo.
5. Zaženite aplikacijo s klikom na Run.

Aplikacijo je mogoče raziskovati v načinu za goste. Za uporabo funkcionalnosti, ki zahtevajo avtentikacijo, se registrirajte ali prijavite z obstoječim uporabniškim računom.

## Zaledni sistem

Mobilna aplikacija uporablja FitGrid REST API, nameščen v okolju Azure Container Apps.

Komunikacija s strežnikom poteka prek protokola HTTPS, avtenticirane zahteve pa uporabljajo dostopni žeton.

Mobilna aplikacija ima samostojen repozitorij, vendar uporablja obstoječi zaledni sistem projekta FitGrid, razvitega pri predmetu Informacijski sistemi.

## Dokumentacija

- [Funkcionalna specifikacija](docs/SPECIFIKACIJA.md)
- [OpenAPI specifikacija](docs/openapi.yaml)
- [Zaslonske slike](docs/img/)

## Izvor projekta

FitGrid Mobile temelji na mobilnem odjemalcu projekta FitGrid, razvitem pri predmetu Informacijski sistemi. Za potrebe predmeta Elektronsko in mobilno poslovanje je mobilna aplikacija prenesena v samostojen repozitorij s pripadajočo funkcionalno in tehnično dokumentacijo.

## Status projekta

Različica aplikacije: 1.0

Projekt je pripravljen v okviru študijskega leta 2026/27.