# FitGrid Mobile: funkcionalna specifikacija

| | |
|---|---|
| **Člani** | Lara Smodiš |
| **Repozitorij** | https://github.com/larasmodis/FitGrid-Mobile |
| **Platforma in orodja** | Android, Kotlin, Jetpack Compose, Android Studio |
| **Različica dokumenta** | 0.5, 27. 12. 2026 |

---

## 1. Uvod

### 1.1 Namen

FitGrid Mobile je mobilna aplikacija, ki združuje ponudbo športnih igrišč, rekreativnih aktivnosti in vodenih vadb ter omogoča njihovo rezerviranje prek mobilne naprave. Športnikom omogoča iskanje primernih športnih storitev glede na njihove preference in razpoložljive termine, ponudnikom pa objavljanje in upravljanje ponudbe ter rezervacij.

Aplikacija predstavlja rešitev na področju elektronskega in mobilnega poslovanja, saj digitalizira postopek iskanja, ponudbe in rezerviranja športnih storitev.

### 1.2 Uporabniki

| Vloga | Opis |
|---|---|
| Gost | Neprijavljeni uporabnik, ki želi pregledovati in raziskovati športno ponudbo brez ustvarjenega uporabniškega računa. |
| Športnik | Registrirani uporabnik, ki želi poiskati športno storitev, rezervirati termin, spremljati svoje rezervacije in ocenjevati storitve. |
| Ponudnik športnih storitev | Registrirani uporabnik, ki želi upravljati športne storitve, razpoložljive termine in prejete rezervacije. |

### 1.3 Obseg

**Aplikacija omogoča:**

- Registracijo uporabniškega računa.
- Prijavo in odjavo uporabnika.
- Brskanje po športni ponudbi brez prijave.
- Iskanje in filtriranje športnih storitev.
- Pregled podrobnosti posamezne športne storitve.
- Pregled razpoložljivih terminov.
- Rezerviranje športnih storitev.
- Pregled lastnih rezervacij.
- Upravljanje rezervacij.
- Pregled, oddajanje in urejanje ocen športnih storitev.
- Pregled uporabniškega profila.
- Upravljanje športnih storitev s strani ponudnikov.
- Upravljanje terminov s strani ponudnikov.
- Varno lokalno shranjevanje avtentikacijskega žetona.
- Lokalno predpomnjenje športne ponudbe.
- Izmenjavo podatkov z oddaljenim strežnikom prek REST API-ja.
- Pregled nedavno ogledanih športnih storitev.
- Pregled priljubljenih športnih storitev.
- Razvrščanje športne ponudbe po naraščajoči ceni.
- Evidentiranje prejema računov, plačil in simuliranih vračil.

**Izven obsega** (v tej različici aplikacija tega ne dela):

- Neposredno izvajanje spletnih plačil prek zunanjih plačilnih sistemov.
- Samodejno izdajanje računov in izvajanje denarnih vračil.
- Integracija z zunanjimi ponudniki avtentikacije, kot sta Google in Apple.
- Pametno iskanje z uporabo velikih jezikovnih modelov (LLM).
- Rezerviranje športnih storitev prek pogovornega AI agenta.
- Podpora operacijskemu sistemu iOS.
- Razvoj samostojnega zalednega sistema, saj aplikacija uporablja obstoječi FitGrid REST API.

### 1.4 Slovar pojmov

| Pojem | Pomen v tej aplikaciji |
|---|---|
| Športnik | Registrirani uporabnik, ki išče in rezervira športne storitve. |
| Gost | Uporabnik, ki aplikacijo uporablja brez prijave. |
| Ponudnik | Uporabnik, ki objavlja in upravlja športne storitve ter pripadajoče termine in rezervacije. |
| Športni objekt | Fizična lokacija, na kateri se izvaja ena ali več športnih storitev. |
| Športna storitev | Posamezna športna aktivnost, ki jo ponudnik ponuja uporabnikom, na primer najem teniškega igrišča ali vodena vadba pilatesa. |
| Termin | Časovno obdobje, v katerem je športna storitev na voljo za rezervacijo. |
| Rezervacija | Zapis, ki povezuje športnika z izbranim terminom športne storitve. |
| Ocena | Povratna informacija športnika o posamezni športni storitvi. |
| Avtentikacija | Postopek preverjanja identitete uporabnika pri prijavi v aplikacijo. |
| Avtentikacijski žeton | Podatek, ki ga aplikacija uporablja za dokazovanje identitete prijavljenega uporabnika pri zahtevah do strežnika. |
| REST API | Programski vmesnik, prek katerega mobilna aplikacija komunicira z zalednim sistemom FitGrid. |
| Predpomnilnik | Lokalna shramba predhodno pridobljenih podatkov o športni ponudbi, ki zmanjšuje potrebo po ponovnem pridobivanju podatkov s strežnika. |

---

## 2. Funkcionalne zahteve

**Prioritete (MoSCoW):**

- **Must:** ključne funkcionalnosti, brez katerih aplikacija ne more izpolnjevati svojega osnovnega namena.
- **Should:** pomembne funkcionalnosti, ki dopolnjujejo osnovno uporabniško izkušnjo.
- **Could:** dodatne funkcionalnosti, ki povečujejo uporabno vrednost aplikacije.
- **Won't:** funkcionalnosti, ki so zavestno izključene iz obsega trenutne različice.

### US-01: Registracija uporabniškega računa

**Kot** gost **želim** ustvariti uporabniški račun, **da** lahko uporabljam funkcionalnosti, ki zahtevajo avtentikacijo.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna registracija
  Given uporabnik še nima uporabniškega računa
  When vnese veljavne zahtevane podatke in potrdi registracijo
  Then strežnik ustvari nov uporabniški račun
  And uporabnik se lahko prijavi z ustvarjenim računom

Scenario: Registracija z že obstoječim e-poštnim naslovom
  Given uporabniški račun z vnesenim e-poštnim naslovom že obstaja
  When uporabnik poskuša ustvariti nov račun z istim naslovom
  Then registracija ni uspešna
  And aplikacija prikaže obvestilo o napaki
  And nov račun ni ustvarjen

Scenario: Gesli se ne ujemata
  Given uporabnik izpolnjuje registracijski obrazec
  When vnese različni vrednosti gesla in potrditve gesla
  Then aplikacija prepreči uspešno oddajo registracije
```

### US-02: Prijava v uporabniški račun

**Kot** registrirani uporabnik **želim** dostopati do svojega uporabniškega računa, **da** lahko uporabljam funkcionalnosti, ki pripadajo moji vlogi.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna prijava
  Given uporabnik ima obstoječi uporabniški račun
  When vnese pravilen e-poštni naslov in geslo
  Then aplikacija uporabnika uspešno prijavi
  And omogoči dostop do funkcionalnosti njegove uporabniške vloge

Scenario: Napačno geslo
  Given uporabnik ima obstoječi uporabniški račun
  When vnese napačno geslo
  Then aplikacija prikaže obvestilo o neuspešni prijavi
  And uporabnik ostane neprijavljen

Scenario: Prijava brez internetne povezave
  Given naprava nima internetne povezave
  When uporabnik poskuša izvesti prijavo
  Then aplikacija prikaže obvestilo o neuspešni omrežni zahtevi
  And uporabnik ni prijavljen
```

### US-03: Brskanje v načinu za goste

**Kot** gost **želim** pregledovati športno ponudbo brez registracije, **da** se lahko seznanim s ponudbo pred ustvarjanjem računa.

**Prioriteta:** Should

```gherkin
Scenario: Nadaljevanje brez prijave
  Given uporabnik ni prijavljen
  When izbere nadaljevanje v načinu za goste
  Then aplikacija omogoči pregled športne ponudbe

Scenario: Dostop do zaščitene funkcionalnosti
  Given uporabnik uporablja aplikacijo kot gost
  When poskuša rezervirati športni termin
  Then rezervacija ni ustvarjena brez avtentikacije
```

### US-04: Pregled športne ponudbe

**Kot** športnik ali gost **želim** pregledovati razpoložljive športne storitve, **da** lahko izberem aktivnost, ki me zanima.

**Prioriteta:** Must

```gherkin
Scenario: Uspešen prikaz ponudbe
  Given so športne storitve na voljo na strežniku
  When uporabnik odpre pregled športne ponudbe
  Then aplikacija prikaže seznam pridobljenih športnih storitev

Scenario: Prazna športna ponudba
  Given strežnik vrne prazen seznam športnih storitev
  When uporabnik odpre pregled ponudbe
  Then aplikacija ne prikaže neobstoječih storitev
  And ostane uporabna brez sesutja
```

### US-05: Iskanje športnih storitev

**Kot** športnik ali gost **želim** iskati športne storitve z besedilnim vnosom, **da** najdem ponudbo, ki ustreza mojemu zanimanju.

**Prioriteta:** Must

```gherkin
Scenario: Iskanje obstoječe športne storitve
  Given ponudba vsebuje storitev z nazivom Teniško igrišče
  When uporabnik v iskalno polje vnese ustrezen iskalni niz
  Then se ustrezna storitev prikaže med rezultati iskanja

Scenario: Iskanje brez rezultatov
  Given uporabnik pregleduje športno ponudbo
  When vnese iskalni niz, ki ne ustreza nobeni storitvi
  Then aplikacija prikaže prazen rezultat iskanja
  And uporabnik lahko spremeni iskalni niz
```

### US-06: Filtriranje športne ponudbe

**Kot** športnik ali gost **želim** omejiti prikaz športne ponudbe z izbiro filtrov, **da** pregledam samo storitve, ki ustrezajo mojim preferencam.

**Prioriteta:** Must

```gherkin
Scenario: Filtriranje po športni kategoriji
  Given ponudba vsebuje storitve iz različnih športnih kategorij
  When uporabnik izbere kategorijo tenis
  Then rezultati vsebujejo samo storitve, ki ustrezajo izbrani kategoriji

Scenario: Filter brez ustreznih storitev
  Given nobena športna storitev ne ustreza izbranim kriterijem
  When uporabnik uporabi filtre
  Then aplikacija prikaže prazen seznam rezultatov

Scenario: Odstranitev filtrov
  Given uporabnik ima nastavljene filtre
  When odstrani aktivne filtre
  Then rezultati niso več omejeni z odstranjenimi kriteriji
```

### US-07: Pregled podrobnosti športne storitve

**Kot** športnik ali gost **želim** pregledati podrobnosti športne storitve, **da** se lahko odločim, ali mi ponudba ustreza.

**Prioriteta:** Must

```gherkin
Scenario: Prikaz podrobnosti
  Given uporabnik pregleduje seznam športnih storitev
  When izbere posamezno športno storitev
  Then aplikacija prikaže podrobnosti izbrane storitve
  And uporabniku omogoči pregled podatkov o ponudbi

Scenario: Storitev ni več dostopna
  Given izbrana športna storitev na strežniku ni več dostopna
  When uporabnik poskuša odpreti njene podrobnosti
  Then aplikacija obravnava napako pri pridobivanju podatkov
  And ne prikaže neobstoječe storitve kot razpoložljive
```

### US-08: Pregled razpoložljivih terminov

**Kot** športnik **želim** pregledati razpoložljive termine športne storitve, **da** lahko izberem termin, ki mi časovno ustreza.

**Prioriteta:** Must

```gherkin
Scenario: Storitev ima razpoložljive termine
  Given športna storitev ima razpoložljive termine
  When uporabnik odpre pregled terminov
  Then aplikacija prikaže termine, pridobljene s strežnika
  And uporabnik lahko izbere razpoložljiv termin

Scenario: Storitev nima razpoložljivih terminov
  Given športna storitev nima prostih terminov
  When uporabnik odpre pregled terminov
  Then aplikacija ne ponudi neobstoječega termina za rezervacijo
```

### US-09: Rezervacija športnega termina

**Kot** športnik **želim** rezervirati razpoložljiv termin športne storitve, **da** si zagotovim udeležbo pri izbrani aktivnosti.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna rezervacija
  Given uporabnik je prijavljen kot športnik
  And izbrani termin je razpoložljiv
  When uporabnik izpolni zahtevane podatke in potrdi rezervacijo
  Then strežnik ustvari rezervacijo
  And rezervacija je dostopna med uporabnikovimi rezervacijami

Scenario: Termin ni več razpoložljiv
  Given uporabnik je izbral termin
  And termin medtem ni več razpoložljiv
  When uporabnik potrdi rezervacijo
  Then strežnik zavrne zahtevo
  And aplikacija prikaže obvestilo o neuspešni rezervaciji

Scenario: Prekinjena internetna povezava
  Given uporabnik je izbral termin
  And naprava nima internetne povezave
  When uporabnik poskuša potrditi rezervacijo
  Then aplikacija obravnava napako omrežne zahteve
  And ne prikaže nepotrjene rezervacije kot uspešno ustvarjene
```

### US-10: Pregled lastnih rezervacij

**Kot** športnik **želim** pregledovati svoje rezervacije, **da** lahko spremljam rezervirane aktivnosti in njihovo trenutno stanje.

**Prioriteta:** Must

```gherkin
Scenario: Uporabnik ima rezervacije
  Given prijavljeni uporabnik ima ustvarjene rezervacije
  When odpre zaslon Moje rezervacije
  Then aplikacija prikaže njegove rezervacije
  And prikaže njihova trenutna stanja

Scenario: Uporabnik nima rezervacij
  Given prijavljeni uporabnik nima ustvarjenih rezervacij
  When odpre zaslon Moje rezervacije
  Then aplikacija prikaže prazen seznam rezervacij

Scenario: Ločevanje rezervacij uporabnikov
  Given v sistemu obstajajo rezervacije več uporabnikov
  When športnik odpre seznam svojih rezervacij
  Then seznam ne vsebuje zasebnih rezervacij drugih športnikov
```

### US-11: Preklic rezervacije

**Kot** športnik **želim** preklicati svojo rezervacijo, kadar je preklic dovoljen, **da** sprostim termin, ki ga ne morem več izkoristiti.

**Prioriteta:** Must

```gherkin
Scenario: Uspešen preklic rezervacije
  Given uporabnik ima rezervacijo, ki jo je dovoljeno preklicati
  When potrdi preklic rezervacije
  Then strežnik zabeleži preklic
  And aplikacija prikaže posodobljeno stanje rezervacije

Scenario: Preklic ni dovoljen
  Given rezervacije v trenutnem stanju ni dovoljeno preklicati
  When uporabnik poskuša izvesti preklic
  Then preklic ni izveden
  And stanje rezervacije ostane nespremenjeno
```

### US-12: Pregled ocen športnih storitev

**Kot** športnik ali gost **želim** pregledovati ocene športnih storitev, **da** lahko pri izbiri upoštevam izkušnje drugih uporabnikov.

**Prioriteta:** Should

```gherkin
Scenario: Storitev vsebuje ocene
  Given za športno storitev obstajajo oddane ocene
  When uporabnik odpre pregled ocen
  Then aplikacija prikaže ocene izbrane športne storitve

Scenario: Storitev še nima ocen
  Given za športno storitev še ni oddanih ocen
  When uporabnik odpre pregled ocen
  Then aplikacija prikaže prazen seznam ocen
  And ne prikazuje izmišljenih ocen
```

### US-13: Oddaja ocene

**Kot** športnik **želim** oddati oceno športne storitve, **da** lahko svojo izkušnjo delim z drugimi uporabniki.

**Prioriteta:** Should

```gherkin
Scenario: Uspešna oddaja ocene
  Given uporabnik je prijavljen
  And izpolnjuje pogoje za ocenjevanje športne storitve
  When vnese veljavno oceno in potrdi oddajo
  Then strežnik shrani oceno
  And ocena je dostopna v pregledu ocen storitve

Scenario: Uporabnik ne izpolnjuje pogojev za ocenjevanje
  Given uporabnik nima pravice do oddaje ocene za izbrano storitev
  When poskuša oddati oceno
  Then ocena ni ustvarjena
```

### US-14: Urejanje lastne ocene

**Kot** športnik **želim** urediti svojo obstoječo oceno, **da** lahko popravim ali dopolnim povratno informacijo.

**Prioriteta:** Could

```gherkin
Scenario: Uspešno urejanje ocene
  Given prijavljeni uporabnik ima obstoječo lastno oceno
  When spremeni vsebino ocene in potrdi spremembe
  Then strežnik shrani posodobljeno oceno
  And aplikacija prikaže spremenjeno vsebino

Scenario: Urejanje ocene drugega uporabnika
  Given ocena pripada drugemu uporabniku
  When uporabnik poskuša spremeniti oceno
  Then sprememba ni dovoljena
  And prvotna ocena ostane nespremenjena
```

### US-15: Pregled uporabniškega profila

**Kot** registrirani uporabnik **želim** pregledati svoj uporabniški profil, **da** imam vpogled v podatke o svojem računu.

**Prioriteta:** Should

```gherkin
Scenario: Prikaz uporabniškega profila
  Given uporabnik je uspešno prijavljen
  When odpre zaslon uporabniškega profila
  Then aplikacija prikaže podatke njegovega uporabniškega računa

Scenario: Dostop do profila brez prijave
  Given uporabnik ni prijavljen
  When poskuša dostopati do zaščitenih podatkov profila
  Then aplikacija ne razkrije zasebnih podatkov uporabniškega računa
```

### US-16: Odjava iz uporabniškega računa

**Kot** prijavljeni uporabnik **želim** zaključiti svojo uporabniško sejo, **da** drugi uporabniki naprave ne morejo dostopati do mojega računa.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna odjava
  Given uporabnik je prijavljen v aplikacijo
  When izbere odjavo
  Then aplikacija odstrani lokalno shranjeni avtentikacijski žeton
  And uporabnik ni več prijavljen

Scenario: Dostop do zaščitene funkcionalnosti po odjavi
  Given uporabnik se je odjavil
  When poskuša dostopati do funkcionalnosti, ki zahteva prijavo
  Then aplikacija ne omogoči dostopa brez ponovne avtentikacije
```

### US-17: Upravljanje športnih storitev

**Kot** ponudnik športnih storitev **želim** upravljati podatke o svoji športni ponudbi, **da** uporabniki dostopajo do aktualnih informacij.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna sprememba športne storitve
  Given uporabnik je prijavljen kot ponudnik
  And ima pravico upravljati izbrano športno storitev
  When spremeni podatke storitve in potrdi spremembe
  Then strežnik shrani posodobljene podatke
  And aplikacija prikaže posodobljeno športno storitev

Scenario: Neveljavni podatki športne storitve
  Given ponudnik ureja športno storitev
  When vnese neveljavne zahtevane podatke
  Then sprememba ni uspešno shranjena

Scenario: Upravljanje storitve drugega ponudnika
  Given športna storitev pripada drugemu ponudniku
  When uporabnik poskuša spremeniti podatke storitve
  Then sprememba ni dovoljena
```

### US-18: Upravljanje športnih terminov

**Kot** ponudnik športnih storitev **želim** upravljati termine svojih športnih storitev, **da** športnikom omogočim rezervacijo razpoložljivih časovnih obdobij.

**Prioriteta:** Must

```gherkin
Scenario: Uspešno dodajanje termina
  Given ponudnik ima pravico upravljati športno storitev
  When vnese veljavne podatke novega termina in potrdi dodajanje
  Then strežnik ustvari nov termin
  And termin je dostopen v pregledu terminov storitve

Scenario: Neveljavno časovno obdobje
  Given ponudnik ustvarja nov termin
  When vnese čas zaključka, ki ni poznejši od časa začetka
  Then neveljaven termin ni ustvarjen
```

### US-19: Upravljanje prejetih rezervacij

**Kot** ponudnik športnih storitev **želim** pregledovati in obravnavati prejete rezervacije, **da** lahko organiziram izvajanje svojih športnih storitev.

**Prioriteta:** Must

```gherkin
Scenario: Pregled prejetih rezervacij
  Given ponudnik je prijavljen
  And za njegove športne storitve obstajajo rezervacije
  When odpre zaslon za upravljanje rezervacij
  Then aplikacija prikaže rezervacije njegovih športnih storitev

Scenario: Uspešna sprememba stanja rezervacije
  Given ponudnik ima pravico upravljati izbrano rezervacijo
  And zahtevana sprememba stanja je dovoljena
  When potrdi spremembo stanja
  Then strežnik shrani novo stanje rezervacije
  And aplikacija prikaže posodobljeno stanje

Scenario: Nedovoljena sprememba stanja rezervacije
  Given zahtevana sprememba stanja rezervacije ni dovoljena
  When ponudnik poskuša izvesti spremembo
  Then strežnik zavrne spremembo
  And prvotno stanje rezervacije ostane nespremenjeno
```

### US-20: Pregled nedavno ogledanih športnih storitev

**Kot** uporabnik **želim** dostopati do nedavno ogledanih športnih storitev, **da** lahko ponovno najdem ponudbo, ki sem jo že raziskoval.

**Prioriteta:** Could

```gherkin
Scenario: Prikaz nedavno ogledanih storitev
  Given uporabnik je predhodno odprl podrobnosti športnih storitev
  When izbere kategorijo Nedavno
  Then aplikacija prikaže dostopne storitve iz lokalne zgodovine
  And nazadnje izbrana storitev je prikazana prva

Scenario: Prazna zgodovina ogledov
  Given uporabnik še ni izbral nobene športne storitve
  When izbere kategorijo Nedavno
  Then aplikacija prikaže sporočilo "Še ni nedavno ogledanih storitev."

Scenario: Omejitev zgodovine
  Given zgodovina vsebuje deset različnih športnih storitev
  When uporabnik izbere novo športno storitev
  Then zgodovina vsebuje največ deset različnih storitev
  And najstarejša storitev je odstranjena iz zgodovine
```

### US-21: Pregled priljubljenih športnih storitev

**Kot** prijavljeni uporabnik **želim** pregledovati priljubljene športne storitve, **da** lahko odkrijem ponudbo z večjim številom uporabniških ocen.

**Prioriteta:** Could

```gherkin
Scenario: Razvrščanje priljubljenih storitev
  Given športna ponudba vsebuje storitve z različnim številom ocen
  When uporabnik izbere kategorijo Priljubljeno
  Then aplikacija prikaže storitve z najmanj eno oceno
  And jih razvrsti po padajočem številu ocen

Scenario: Ponudba brez ocen
  Given nobena prikazana športna storitev še nima ocene
  When uporabnik izbere kategorijo Priljubljeno
  Then aplikacija prikaže sporočilo "Še ni ocenjenih storitev."
```

### US-22: Pregled cenovno ugodnih športnih storitev

**Kot** športnik ali gost **želim** pregledovati športne storitve po naraščajoči ceni, **da** lažje najdem cenovno dostopno ponudbo.

**Prioriteta:** Should

```gherkin
Scenario: Razvrščanje športnih storitev po ceni
  Given športna ponudba vsebuje storitve s cenami 20, 10 in 15 evrov na termin
  When uporabnik izbere kategorijo Ugodno
  Then aplikacija prikaže storitve v vrstnem redu 10, 15 in 20 evrov

Scenario: Prazna ponudba
  Given nobena športna storitev ne ustreza aktivnim filtrom
  When uporabnik izbere kategorijo Ugodno
  Then aplikacija ne prikaže neobstoječih storitev
```
### US-23: Evidentiranje plačil in vračil

**Kot** ponudnik športnih storitev **želim** evidentirati prejem računa, izvedeno plačilo in simulirano vračilo denarja, **da** lahko spremljam finančno stanje posamezne rezervacije.

**Prioriteta:** Should

```gherkin
Scenario: Uspešno evidentiranje plačila
  Given ponudnik upravlja rezervacijo, za katero je evidentiranje plačila dovoljeno
  When potrdi prejem plačila
  Then strežnik posodobi stanje plačila na paid
  And aplikacija prikaže posodobljene podatke rezervacije

Scenario: Evidentiranje prejema računa
  Given rezervacija uporablja plačilo po računu
  And ponudnik ima pravico evidentirati prejem računa
  When vnese veljaven datum in čas prejema računa
  Then strežnik shrani podatek invoiceReceivedAt

Scenario: Simulirano vračilo denarja
  Given rezervacija izpolnjuje pogoje za evidentiranje vračila
  When ponudnik potrdi vračilo
  Then strežnik posodobi stanje plačila na refunded

Scenario: Nedovoljena sprememba stanja plačila
  Given rezervacija ne izpolnjuje pogojev za zahtevano spremembo
  When ponudnik poskuša spremeniti stanje plačila
  Then strežnik zavrne zahtevo
  And prvotno stanje plačila ostane nespremenjeno
```

Aplikacija omogoča evidentiranje plačil in simuliranih vračil, ne izvaja pa dejanskih finančnih transakcij.

### Won't (zavestno izpuščeno)

- **Integracija plačilnih sistemov:** aplikacija ne izvaja neposrednih finančnih transakcij prek zunanjih ponudnikov plačil.
- **Samodejno izdajanje računov:** izdajanje računov ni del mobilnega odjemalca.
- **Samodejno vračilo denarja:** aplikacija ne upravlja dejanskih denarnih vračil.
- **Prijava prek zunanjih ponudnikov:** aplikacija uporablja obstoječi sistem avtentikacije FitGrid.
- **Pametno iskanje z LLM:** trenutna mobilna različica uporablja običajno iskanje in filtriranje športne ponudbe.
- **Pogovorni AI agent:** ni del funkcionalnega obsega seminarske naloge EMP.
- **Različica za iOS:** razvoj je omejen na platformo Android.
- **Oddajanje rezervacij brez internetne povezave:** za ustvarjanje rezervacije je potrebna komunikacija s strežnikom, ki preveri razpoložljivost termina.

---

## 3. Nefunkcionalne zahteve

Nefunkcionalne zahteve opredeljujejo kakovost mobilne aplikacije FitGrid Mobile z vidika zmogljivosti, varnosti, zanesljivosti, uporabnosti, združljivosti in vzdrževanja. Kategorije kakovosti izhajajo iz standarda ISO/IEC 25010, varnostne zahteve pa so razvrščene glede na kategorije OWASP MASVS.

| Oznaka | Kategorija | Zahteva | Kako preverimo |
|---|---|---|---|
| NFR-01 | Zmogljivost | Seznam do 100 športnih storitev se po prejemu podatkov s strežnika prikaže v največ 2 sekundah na emulatorju Pixel 8. | Izmerimo čas med prejemom odgovora REST API-ja in prikazom seznama. |
| NFR-02 | Zmogljivost | Aplikacija med čakanjem na oddaljene podatke prikaže indikator nalaganja. Uporabniški vmesnik med izvajanjem omrežne zahteve ostane odziven. | Upočasnimo omrežno povezavo emulatorja in preverimo prikaz nalaganja ter odzivnost vmesnika. |
| NFR-03 | Zmogljivost | Prehod med dvema že naloženima zaslonoma traja največ 1 sekundo na emulatorju Pixel 8. | Izmerimo čas prehoda med zaslonoma brez dodatne omrežne zahteve. |
| NFR-04 | Varnost (MASVS-NETWORK) | Vsa komunikacija produkcijske mobilne aplikacije s strežnikom FitGrid poteka prek protokola HTTPS. | Pregledamo konfiguracijo Retrofit in omrežne zahteve aplikacije. |
| NFR-05 | Varnost (MASVS-STORAGE) | Avtentikacijski žeton je šifriran z algoritmom AES-256-GCM z uporabo knjižnice Google Tink. Kriptografski ključ je shranjen v Android Keystore, šifrirani žeton pa v DataStore. | Pregledamo implementacijo razreda SecureTokenStore in vsebino lokalne shrambe. |
| NFR-06 | Varnost (MASVS-AUTH) | Vse zahteve do zaščitenih funkcionalnosti vsebujejo veljaven dostopni žeton. Brez veljavnega žetona strežnik ne omogoči dostopa do zaščitenih podatkov. | Izvedemo zahtevo brez žetona in z neveljavnim žetonom ter preverimo zavrnitev dostopa. |
| NFR-07 | Varnost (MASVS-AUTH) | Športnik ne more upravljati športnih storitev drugih ponudnikov ali dostopati do zasebnih rezervacij drugih športnikov. | Preverimo dostop z uporabniškimi računi različnih vlog. |
| NFR-08 | Varnost (MASVS-AUTH) | Po odjavi aplikacija odstrani lokalno shranjeni avtentikacijski žeton in ne omogoča dostopa do zaščitenih zaslonov brez ponovne prijave. | Izvedemo odjavo in poskusimo ponovno dostopati do zaščitene funkcionalnosti. |
| NFR-09 | Varnost (MASVS-PRIVACY) | Gesla in avtentikacijski žetoni se ne izpisujejo v dnevniške zapise aplikacije. | Pregledamo izvorno kodo in izpis Android Logcat med prijavo, registracijo in odjavo. |
| NFR-10 | Zanesljivost | Ob izgubi internetne povezave aplikacija prikaže predhodno predpomnjene podatke o športnih storitvah, če so na voljo. | Najprej naložimo športno ponudbo, nato izključimo internetno povezavo in ponovno odpremo pregled ponudbe. |
| NFR-11 | Zanesljivost | Če omrežna zahteva ni uspešna, aplikacija prikaže obvestilo o napaki in se ne sesuje. | Izključimo internetno povezavo med prijavo, nalaganjem podatkov in oddajo rezervacije. |
| NFR-12 | Zanesljivost | Aplikacija rezervacije ne označi kot uspešno ustvarjene, dokler ne prejme uspešnega odgovora strežnika. | Simuliramo neuspešno zahtevo za ustvarjanje rezervacije in preverimo prikaz rezultata. |
| NFR-13 | Zanesljivost | Uspešno registrirani uporabniki in potrjene rezervacije ostanejo shranjeni po zaprtju mobilne aplikacije, ponovnem zagonu naprave in običajni ponovni namestitvi zalednega sistema. | Ustvarimo testni račun in rezervacijo ter preverimo njuno dostopnost po ponovnem zagonu. Ob nadzorovanem deployu preverimo tudi obstojnost strežniških podatkov. |
| NFR-14 | Združljivost | Aplikacija podpira naprave z operacijskim sistemom Android 8.0 (API 26) ali novejšim. | Preverimo nastavitev minSdk in izvedemo zagon na emulatorju z najnižjo podprto različico Androida. |
| NFR-15 | Uporabnost | Glavni uporabniški vmesnik je v slovenščini. | Pregledamo besedila zaslonov, navigacije, obrazcev in uporabniških obvestil. |
| NFR-16 | Dostopnost | Interaktivni elementi imajo dotikalno površino najmanj 48 × 48 dp. | Pregledamo dimenzije interaktivnih komponent v Jetpack Compose. |
| NFR-17 | Dostopnost | Razmerje kontrasta običajnega besedila glede na ozadje znaša najmanj 4,5 : 1. | Izmerimo kontrast uporabljenih kombinacij barv besedila in ozadja. |
| NFR-18 | Vzdrževanje | Izvorna koda ločuje uporabniški vmesnik, upravljanje stanja, repozitorije ter lokalne in oddaljene vire podatkov. | Pregledamo strukturo paketov ui, data, data.local in data.remote ter pripadajoče razrede ViewModel. |
| NFR-19 | Zasebnost | Aplikacija za osnovno delovanje ne zahteva dostopa do kamere, mikrofona, stikov ali natančne lokacije naprave. | Pregledamo AndroidManifest.xml in dovoljenja aplikacije v nastavitvah Androida. |
| NFR-20 | Varnost (MASVS-STORAGE) | Samodejno varnostno kopiranje podatkov aplikacije je onemogočeno z nastavitvijo android:allowBackup="false". | Pregledamo AndroidManifest.xml. |
| NFR-21 | Zanesljivost | Časovna omejitev vzpostavljanja povezave znaša 30 sekund, branja odgovora 90 sekund, pisanja 30 sekund, celotne omrežne zahteve pa 120 sekund. | Pregledamo konfiguracijo OkHttpClient v razredu ApiClient. |
| NFR-22 | Varnost (MASVS-NETWORK) | Aplikacija prepoveduje nešifrirano omrežno komunikacijo z nastavitvijo android:usesCleartextTraffic="false". | Pregledamo AndroidManifest.xml. |

### Pogoji merjenja zmogljivosti

Meritve zmogljivosti se izvajajo pod naslednjimi pogoji:

- Naprava: Android emulator Pixel 8.
- Operacijski sistem: Android API 37.
- Gostiteljski računalnik: MacBook.
- Testni nabor: največ 100 športnih storitev.
- Zaledni sistem: FitGrid REST API v okolju Azure Container Apps.
- Omrežje: delujoča internetna povezava.
- Meritve prikaza podatkov: po prejemu odgovora strežnika.
- Vsaka meritev se ponovi najmanj petkrat.

Čas začetnega zagona oddaljenega strežnika se obravnava ločeno, saj lahko Azure Container Apps zaradi zmanjšanja števila aktivnih instanc na nič potrebuje dodaten čas za ponovno vzpostavitev delovanja.

Med čakanjem na odgovor strežnika mora aplikacija prikazovati stanje nalaganja in ohranjati odzivnost uporabniškega vmesnika.

### Delovanje brez internetne povezave

FitGrid Mobile uporablja oddaljeni strežnik kot glavni vir podatkov. Za lokalno predpomnjenje športne ponudbe uporablja podatkovno bazo Room.

Ob odsotnosti internetne povezave veljajo naslednje omejitve:

| Funkcionalnost | Obnašanje brez povezave |
|---|---|
| Pregled športne ponudbe | Prikaz predhodno predpomnjenih podatkov, če so na voljo. |
| Prvo nalaganje športne ponudbe | Če lokalni podatki niso na voljo, aplikacija prikaže obvestilo o neuspešnem pridobivanju podatkov. |
| Registracija | Ni mogoča. |
| Prijava | Nova prijava ni mogoča brez komunikacije s strežnikom. |
| Ustvarjanje rezervacije | Ni mogoče, saj mora strežnik preveriti razpoložljivost termina. |
| Preklic rezervacije | Ni mogoč brez potrditve strežnika. |
| Oddajanje in urejanje ocen | Ni mogoče brez komunikacije s strežnikom. |
| Upravljanje športnih storitev | Spremembe zahtevajo internetno povezavo. |
| Upravljanje terminov in rezervacij | Spremembe zahtevajo internetno povezavo. |
| Iskanje in filtriranje | Filtri se ponastavijo in niso na voljo med prikazovanjem predpomnjene ponudbe. |
| Kategorije ponudbe | Prikaz kategorij Priljubljeno, Nedavno in Ugodno je med delovanjem brez povezave onemogočen. |
| Upravljanje ponudbe | Dodajanje in urejanje športnih storitev ter upravljanje terminov in rezervacij so onemogočeni v predpomnjenem pregledu ponudbe. |

Predpomnjeni podatki niso zagotovilo trenutne razpoložljivosti športnih terminov. Končno preverjanje razpoložljivosti in ustvarjanje rezervacij potekata na strežniku.

### 3.1 Osebni podatki in dovoljenja

Aplikacija obdeluje osebne podatke, potrebne za avtentikacijo, upravljanje uporabniških računov in izvajanje rezervacij športnih storitev.

| Podatek ali dovoljenje | Zakaj ga potrebujemo | Kdaj ga zahtevamo | Kje je shranjen |
|---|---|---|---|
| Ime in priimek | Identifikacija uporabnika in prikaz uporabniškega profila. | Ob registraciji. | Strežniška podatkovna baza. |
| E-poštni naslov | Identifikacija uporabniškega računa in prijava. | Ob registraciji in prijavi. | Strežniška podatkovna baza. |
| Geslo | Preverjanje identitete uporabnika. | Ob registraciji in prijavi. | Na strežniku v obliki zgoščene vrednosti; mobilna aplikacija gesla ne shranjuje trajno. |
| Uporabniška vloga | Določanje pravic dostopa do funkcionalnosti. | Pri registraciji oziroma pridobivanju podatkov uporabniškega računa. | Strežniška podatkovna baza. |
| Avtentikacijski žeton | Avtentikacija zahtev mobilne aplikacije do REST API-ja. | Po uspešni prijavi. | Lokalna šifrirana shramba na napravi. |
| Podatki o rezervacijah | Izvajanje rezervacij in spremljanje njihovega stanja. | Ob ustvarjanju oziroma upravljanju rezervacije. | Strežniška podatkovna baza. |
| Ocene in komentarji | Prikaz uporabniških izkušenj s športnimi storitvami. | Ob oddaji ali urejanju ocene. | Strežniška podatkovna baza. |
| INTERNET | Komunikacija z oddaljenim strežnikom FitGrid. | Ob namestitvi aplikacije; Android ne zahteva posebne potrditve uporabnika med izvajanjem. | Dovoljenje v AndroidManifest.xml. |
| Telefonska številka | Kontaktni podatek uporabnika. Podatek ni obvezen. | Ob registraciji, če ga uporabnik vnese. | Strežniška podatkovna baza; trajno hrambo preverimo v zalednem sistemu. |
| ACCESS_NETWORK_STATE | Omogoča preverjanje stanja omrežne povezave. | Ob namestitvi aplikacije; posebno potrjevanje med izvajanjem ni potrebno. | Dovoljenje v AndroidManifest.xml. |
| Zgodovina ogledov | Omogoča ponovni dostop do največ desetih nedavno izbranih športnih storitev. | Ob izbiri športne storitve. | Lokalna shramba SharedPreferences (fitgrid_recent), ločeno glede na ID uporabnika oziroma gosta. |

Aplikacija za osnovne funkcionalnosti ne potrebuje dostopa do kamere, mikrofona, stikov ali natančne lokacije naprave.

Podatki o lokacijah športnih objektov se pridobivajo iz kataloga športnih storitev in ne zahtevajo neposrednega pridobivanja trenutne lokacije uporabnikove naprave.

Aplikacija omogoča pregled javne športne ponudbe tudi brez ustvarjanja uporabniškega računa, s čimer omejuje zbiranje osebnih podatkov uporabnikov, ki želijo ponudbo zgolj raziskovati.

### Zaščita lokalno shranjenih avtentikacijskih podatkov

Aplikacija za varno shranjevanje avtentikacijskega žetona uporablja razred `SecureTokenStore`, knjižnico Google Tink in sistemsko shrambo Android Keystore.

Po uspešni avtentikaciji se žeton pred zapisom v lokalno shrambo šifrira z algoritmom AES-256-GCM. Šifrirana vrednost se kodira v zapis Base64 in shrani v DataStore pod ključem `encrypted_access_token`.

Kriptografski ključ je shranjen v Android Keystore pod oznako `fitgrid_session_key`.

Ob napaki pri dešifriranju aplikacija odstrani neveljavni žeton iz lokalne shrambe. Razred omogoča tudi odstranitev žetona ob zaključku uporabniške seje.

Samodejno varnostno kopiranje podatkov aplikacije je onemogočeno, prav tako je prepovedana nešifrirana omrežna komunikacija.

```mermaid
flowchart TD
    A[Avtentikacijski žeton] --> B[Šifriranje AES-256-GCM]
    K[Android Keystore] --> B
    B --> C[Kodiranje Base64]
    C --> D[(DataStore)]
```


---

## 4. Uporabniški vmesnik

Uporabniški vmesnik aplikacije FitGrid Mobile je izdelan z uporabo deklarativnega ogrodja Jetpack Compose in komponent Material 3. Aplikacija uporablja enotno vizualno identiteto, ki vključuje zeleno barvno paleto, kartice športnih storitev, ilustracije športnih kategorij in navigacijske elemente.

Prikazane funkcionalnosti se razlikujejo glede na stanje avtentikacije in uporabniško vlogo. Gost lahko raziskuje javno športno ponudbo, športnik lahko uporablja funkcionalnosti rezerviranja in ocenjevanja, ponudnik pa funkcionalnosti upravljanja športnih storitev.

### 4.1 Tok zaslonov

#### Spodnja navigacijska vrstica

Navigacija aplikacije je prilagojena uporabniški vlogi. Za prikaz spodnje navigacijske vrstice skrbi komponenta `FitGridBottomBar`, ki glede na uporabniško vlogo določi razpoložljive zavihke.

| Uporabniška vloga | Odkrij | Ponudba | Rezervacije | Profil | Prijava |
|---|---|---|---|---|---|
| Gost | Da | Ne | Ne | Ne | Da |
| Športnik (`athlete`) | Da | Ne | Da | Da | Ne |
| Ponudnik (`owner`) | Da | Da | Da | Da | Ne |
| Druge prijavljene vloge | Da | Ne | Ne | Da | Ne |

Aktivni zavihek je vizualno označen z zeleno ikono in svetlo zelenim indikatorjem. Vsak zavihek vsebuje ikono in besedilno oznako.

Komponenta omogoča tudi začasno onemogočanje navigacije oziroma posameznega zavihka Rezervacije.

```mermaid
flowchart TD
    APP[FitGrid Mobile] --> ROLE{Uporabniška vloga}

    ROLE -->|Gost| G[Gost]
    ROLE -->|athlete| A[Športnik]
    ROLE -->|owner| O[Ponudnik]
    ROLE -->|Druga prijavljena vloga| X[Drugi uporabniki]

    G --> D[Odkrij]
    G --> L[Prijava]

    A --> D
    A --> B[Rezervacije]
    A --> P[Profil]

    O --> D
    O --> S[Ponudba]
    O --> B
    O --> P

    X --> D
    X --> P
```

Prikaz navigacijskih zavihkov predstavlja omejitev uporabniškega vmesnika. Pravice dostopa do zaščitenih podatkov in izvajanja operacij mora dodatno preverjati zaledni sistem.

#### Navigacija gosta in športnika

```mermaid
flowchart TD
    START([Zagon aplikacije]) --> LOGIN[Prijava]

    LOGIN -->|Ustvari račun| REGISTER[Registracija]
    REGISTER -->|Prijava| LOGIN
    LOGIN -->|Nadaljuj kot gost| HOME[Domači zaslon]
    LOGIN -->|Uspešna prijava športnika| HOME

    HOME --> SEARCH[Iskanje športnih storitev]
    SEARCH --> FILTER[Filtri]
    FILTER --> SEARCH

    HOME --> DETAIL[Podrobnosti športne storitve]
    SEARCH --> DETAIL

    DETAIL --> BOOK[Izbira termina in rezervacija]
    DETAIL --> REVIEWS[Pregled ocen]

    BOOK -->|Uspešna rezervacija| MYBOOKINGS[Moje rezervacije]
    HOME --> MYBOOKINGS
    MYBOOKINGS --> CANCEL[Preklic rezervacije]

    REVIEWS --> EDITREVIEW[Oddaja ali urejanje ocene]
    EDITREVIEW --> REVIEWS

    HOME --> PROFILE[Uporabniški profil]
    PROFILE -->|Odjava| LOGIN
```

Funkcionalnosti, ki zahtevajo prijavo, so gostom omejene. Rezerviranje, upravljanje lastnih rezervacij in oddajanje ocen zahtevajo avtenticiranega uporabnika z ustreznimi pravicami.

#### Navigacija ponudnika športnih storitev

```mermaid
flowchart TD
    LOGIN[Prijava] -->|Uspešna prijava ponudnika| OWNER[Pregled ponudbe]

    OWNER --> SERVICES[Moje športne storitve]
    SERVICES --> EDIT[Dodajanje ali urejanje storitve]
    EDIT --> SERVICES

    SERVICES --> SLOTS[Upravljanje terminov]
    SLOTS --> SERVICES

    OWNER --> BOOKINGS[Upravljanje rezervacij]
    BOOKINGS --> STATUS[Sprememba stanja rezervacije]
    STATUS --> BOOKINGS

    OWNER --> PROFILE[Uporabniški profil]
    PROFILE -->|Odjava| LOGIN
```

Ponudnik upravlja športne storitve, termine in rezervacije, za katere ima ustrezna dovoljenja.

### 4.2 Zasloni

#### 4.2.1 Prijava

![Prijavni zaslon](img/prijava.png)

Prijavni zaslon omogoča vnos e-poštnega naslova in gesla. Uporabnik lahko izbere prijavo v obstoječi račun, odpre registracijski obrazec ali nadaljuje v načinu za goste.

**Pokriva:** US-02, US-03.

#### 4.2.2 Registracija

![Registracijski zaslon – prvi del](img/registracija-1.png)

![Registracijski zaslon – drugi del](img/registracija-2.png)

Registracijski zaslon omogoča ustvarjanje uporabniškega računa z vnosom osebnih podatkov, e-poštnega naslova, neobvezne telefonske številke, gesla in potrditve gesla ter izbiro uporabniške vloge.

**Pokriva:** US-01.

#### 4.2.3 Domači zaslon

![Domači zaslon](img/domov.png)

Domači zaslon predstavlja osrednjo vstopno točko za raziskovanje športne ponudbe. Prikazuje športne kategorije, športne storitve ter navigacijske elemente za dostop do drugih funkcionalnosti aplikacije.

**Pokriva:** US-03, US-04, US-05, US-06, US-20, US-21, US-22.

#### 4.2.4 Iskanje športnih storitev

![Iskanje športnih storitev](img/iskanje.png)

Uporabnik lahko z besedilnim vnosom poišče športne storitve, ki ustrezajo njegovemu zanimanju. Rezultati iskanja omogočajo nadaljnji pregled posamezne storitve.

**Pokriva:** US-04, US-05, US-07.

#### 4.2.5 Filtri športne ponudbe

![Filtri športne ponudbe](img/filtri.png)

Zaslon omogoča omejevanje prikazane športne ponudbe glede na izbrane kriterije. Uporabnik lahko nastavljene filtre spremeni ali odstrani.

**Pokriva:** US-06.

#### 4.2.6 Podrobnosti športne storitve

![Podrobnosti športne storitve](img/podrobnosti-storitve.png)

Zaslon prikazuje informacije o izbrani športni storitvi. Uporabnik lahko pregleda ponudbo in nadaljuje na pregled terminov, rezervacijo ali pregled ocen.

**Pokriva:** US-07, US-08, US-09, US-12.

#### 4.2.7 Izbira termina in rezervacija

![Rezervacija športnega termina](img/rezervacija.png)

Prijavljeni športnik lahko izbere razpoložljiv termin, vnese zahtevane podatke za rezervacijo in potrdi zahtevo. Aplikacija posreduje zahtevo strežniku, ki preveri razpoložljivost termina.

**Pokriva:** US-08, US-09.

#### 4.2.8 Moje rezervacije

![Moje rezervacije](img/moje-rezervacije.png)

Zaslon omogoča pregled rezervacij prijavljenega športnika in njihovih trenutnih stanj. Uporabnik lahko izvede preklic rezervacije, kadar je ta dovoljen.

**Pokriva:** US-10, US-11.

#### 4.2.9 Pregled ocen

![Pregled ocen](img/ocene.png)

Zaslon prikazuje ocene izbrane športne storitve. Uporabnik lahko pregleda povratne informacije drugih športnikov in na njihovi podlagi oceni primernost ponudbe.

**Pokriva:** US-12, US-13, US-14.

#### 4.2.10 Oddaja in urejanje ocene

![Urejanje ocene](img/urejanje-ocene.png)

Zaslon omogoča oddajanje nove ocene ali spreminjanje obstoječe lastne ocene, če uporabnik izpolnjuje pogoje za ocenjevanje.

**Pokriva:** US-13, US-14.

#### 4.2.11 Uporabniški profil

![Uporabniški profil](img/profil.png)

Uporabniški profil prikazuje podatke prijavljenega uporabnika in omogoča zaključek uporabniške seje z odjavo.

**Pokriva:** US-15, US-16.

#### 4.2.12 Pregled ponudnikovih športnih storitev

![Ponudnikove športne storitve](img/ponudnik-storitve.png)

Ponudnik športnih storitev lahko pregleda svojo ponudbo in dostopa do funkcionalnosti urejanja storitev ter upravljanja pripadajočih terminov.

**Pokriva:** US-17, US-18.

#### 4.2.13 Dodajanje in urejanje športne storitve

![Urejanje športne storitve](img/urejanje-storitve.png)

Zaslon ponudniku omogoča vnos oziroma spreminjanje podatkov o športni storitvi. Spremembe se posredujejo oddaljenemu strežniku.

**Pokriva:** US-17.

#### 4.2.14 Upravljanje terminov

![Upravljanje terminov](img/upravljanje-terminov.png)

Ponudnik lahko upravlja termine svojih športnih storitev in s tem določa časovno razpoložljivost ponudbe.

**Pokriva:** US-18.

#### 4.2.15 Upravljanje prejetih rezervacij

![Upravljanje rezervacij](img/upravljanje-rezervacij.png)

Zaslon omogoča ponudniku pregled prejetih rezervacij in izvajanje dovoljenih sprememb njihovih stanj.

**Pokriva:** US-19, US-23.

---

## 5. Arhitektura

FitGrid Mobile je mobilni odjemalec informacijskega sistema FitGrid, razvit za platformo Android. Aplikacija uporablja večplastno arhitekturo, ki ločuje uporabniški vmesnik, upravljanje stanja, dostop do podatkov ter lokalne in oddaljene podatkovne vire.

Mobilni odjemalec ima samostojen repozitorij in uporablja obstoječi zaledni sistem FitGrid, nameščen v okolju Azure Container Apps.

### 5.1 Kontekst (C4, raven 1)

Kontekstni diagram prikazuje mobilno aplikacijo FitGrid Mobile, njene uporabnike in povezavo z zunanjim informacijskim sistemom FitGrid.

```mermaid
flowchart TB
    G(["Gost"])
    A(["Športnik"])
    O(["Ponudnik športnih storitev"])

    APP["FitGrid Mobile<br/>Mobilna aplikacija Android"]
    EXT["FitGrid<br/>Oddaljeni informacijski sistem"]

    G -->|Raziskovanje športne ponudbe| APP
    A -->|Iskanje, rezerviranje in ocenjevanje| APP
    O -->|Upravljanje ponudbe, terminov in rezervacij| APP

    APP -->|HTTPS / REST / JSON| EXT
```

| Element | Odgovornost |
|---|---|
| Gost | Pregledovanje javne športne ponudbe brez prijave. |
| Športnik | Iskanje športnih storitev, ustvarjanje rezervacij, spremljanje rezervacij in ocenjevanje storitev. |
| Ponudnik športnih storitev | Upravljanje lastnih športnih storitev, terminov in prejetih rezervacij. |
| FitGrid Mobile | Prikaz uporabniškega vmesnika, upravljanje uporabniške seje, lokalna obdelava podatkov in komunikacija z oddaljenim sistemom. |
| Oddaljeni informacijski sistem FitGrid | Avtentikacija, avtorizacija, izvajanje poslovnih pravil in trajna hramba podatkov. |

Mobilna aplikacija ne dostopa neposredno do strežniške podatkovne baze. Vse operacije nad oddaljenimi podatki potekajo prek REST API-ja.

### 5.2 Vsebniki (C4, raven 2)

Sistem sestavljajo mobilna aplikacija, zaledni sistem, strežniška podatkovna baza ter lokalne shrambe na uporabnikovi napravi.

```mermaid
flowchart LR
    U(["Uporabnik"])

    subgraph DEVICE["Naprava Android"]
        APP["FitGrid Mobile<br/>Kotlin / Jetpack Compose"]
        ROOM[("Room / SQLite<br/>Predpomnilnik športnih storitev")]
        DS[("DataStore<br/>Šifrirani avtentikacijski žeton")]
        PREF[("SharedPreferences<br/>Zgodovina ogledov")]
        KS["Android Keystore<br/>Kriptografski ključ"]
    end

    subgraph CLOUD["Zaledni sistem FitGrid"]
        API["FitGrid REST API<br/>Azure Container Apps"]
        DB[("Strežniška podatkovna baza")]
    end

    U --> APP

    APP -->|Branje in zapis ponudbe| ROOM
    APP -->|Branje in zapis žetona| DS
    APP -->|Branje in zapis zgodovine| PREF
    APP -->|Šifriranje in dešifriranje| KS

    APP -->|HTTPS / JSON / Bearer token| API
    API -->|Branje in zapis podatkov| DB
```

#### Opis vsebnikov in lokalnih shramb

| Vsebnik oziroma shramba | Tehnologija | Odgovornost |
|---|---|---|
| Mobilna aplikacija | Kotlin, Jetpack Compose, Material 3 | Prikaz uporabniškega vmesnika in izvajanje uporabniških interakcij. |
| Zaledni sistem | FitGrid REST API, Azure Container Apps | Obdelava zahtev, preverjanje uporabniških pravic in izvajanje poslovnih pravil. |
| Strežniška podatkovna baza | Oddaljena relacijska podatkovna baza | Trajna hramba uporabnikov, športne ponudbe, terminov, rezervacij in ocen. |
| Lokalna podatkovna baza | Room, SQLite | Predpomnjenje športne ponudbe za prikaz ob neuspešni omrežni povezavi. |
| Lokalna shramba seje | DataStore | Hramba šifriranega avtentikacijskega žetona. |
| Lokalna shramba zgodovine | SharedPreferences | Hramba največ desetih različnih ID-jev nedavno izbranih športnih storitev za posameznega uporabnika oziroma gosta. |
| Sistemska kriptografska shramba | Android Keystore | Hramba kriptografskega ključa za zaščito avtentikacijskega žetona. |

#### Komunikacija med mobilno aplikacijo in zalednim sistemom

Mobilna aplikacija komunicira z oddaljenim sistemom prek protokola HTTPS. Podatki se izmenjujejo v formatu JSON, zahteve avtenticiranih uporabnikov pa praviloma vsebujejo glavo `Authorization` z dostopnim žetonom.

Zahtevi za prijavo in registracijo se pošljeta brez dodajanja predhodno shranjenega avtentikacijskega žetona.

Oddaljeni strežnik predstavlja glavni vir poslovnih podatkov. Lokalni predpomnilnik je namenjen prikazu zadnje uspešno pridobljene športne ponudbe in ne predstavlja neodvisnega vira podatkov za ustvarjanje rezervacij.

### 5.3 Plasti aplikacije

Mobilna aplikacija uporablja arhitekturo, ki temelji na ločevanju predstavitvene in podatkovne plasti. Upravljanje stanja uporabniškega vmesnika je izvedeno z razredi ViewModel.

Uporabniški vmesnik je izdelan z ogrodjem Jetpack Compose in komponentami Material 3. Razredi ViewModel uporabljajo StateFlow in Kotlin Coroutines za upravljanje stanja ter izvajanje asinhronih operacij. Podatkovna plast uporablja repozitorije, ki omogočajo dostop do oddaljenih podatkov prek Retrofit, OkHttp in Gson ter do lokalnega predpomnilnika prek Room. Za zaščito uporabniške seje se uporabljajo DataStore, Google Tink in Android Keystore. Zgodovina ogledov se upravlja neposredno v komponenti `ServicesScreen` z uporabo SharedPreferences.

```mermaid
flowchart TD
    subgraph UI["Predstavitvena plast"]
        MAIN["MainActivity / FitGridApp<br/>Navigacija"]
        SCREENS["Jetpack Compose<br/>Uporabniški zasloni"]
    end

    subgraph STATE["Upravljanje stanja"]
        VM["ViewModel<br/>StateFlow / Coroutines"]
    end

    subgraph DATA["Podatkovna plast"]
        REPO["Repository"]
        CACHE["ServiceCache"]
        CLIENT["ApiClient / FitGridApi"]
        INTERCEPTOR["AuthInterceptor"]
        TOKEN["SecureTokenStore"]
    end

    subgraph LOCAL["Lokalni podatkovni viri"]
        ROOM[("Room / SQLite")]
        PREF[("SharedPreferences")]
        DS[("DataStore")]
        KS["Android Keystore"]
    end

    API["Oddaljeni FitGrid REST API"]

    MAIN --> SCREENS
    SCREENS --> VM
    VM --> REPO

    REPO --> CACHE
    REPO --> CLIENT

    CACHE --> ROOM

    CLIENT --> INTERCEPTOR
    INTERCEPTOR --> TOKEN
    INTERCEPTOR -->|HTTPS| API

    TOKEN --> DS
    TOKEN --> KS

    SCREENS -->|Zgodovina ogledov| PREF
```

#### Predstavitvena plast

Predstavitvena plast skrbi za prikaz podatkov, uporabniške interakcije, navigacijo in prikaz stanj aplikacije.

Glavne komponente:

- `MainActivity`: vstopna točka mobilne aplikacije.
- `FitGridApp`: osrednja komponenta za upravljanje navigacijskega stanja in prikaz zaslonov.
- `ServicesScreen`: pregled športne ponudbe, prikaz kategorij, zgodovine ogledov in filtrov.
- `FitGridBottomBar`: spodnja navigacijska vrstica, prilagojena uporabniški vlogi.
- Namenske komponente zaslonov za avtentikacijo, rezervacije, ocene, profil in upravljanje športne ponudbe.

Navigacija temelji na stanju komponent Jetpack Compose in uporabniški vlogi.

#### Upravljanje stanja

Razredi ViewModel ločujejo upravljanje podatkov in stanja zaslonov od neposrednega izrisovanja uporabniškega vmesnika.

Primeri razredov:

| Razred | Odgovornost |
|---|---|
| AuthViewModel | Upravljanje stanja avtentikacije. |
| RegisterViewModel | Upravljanje registracijskega obrazca. |
| ServicesViewModel | Pridobivanje, iskanje in filtriranje športne ponudbe. |
| ServiceDetailViewModel | Upravljanje podatkov izbrane športne storitve. |
| ServiceEditorViewModel | Dodajanje in urejanje športnih storitev. |
| BookingViewModel | Upravljanje postopka rezervacije termina. |
| MyBookingsViewModel | Pridobivanje in upravljanje lastnih rezervacij. |
| ManageBookingsViewModel | Upravljanje prejetih rezervacij ponudnika. |
| ManageTimeSlotsViewModel | Upravljanje terminov športnih storitev. |
| ReviewsViewModel | Pridobivanje in prikaz ocen. |
| ReviewEditorViewModel | Oddajanje in urejanje ocen. |

Razred `ServicesViewModel` uporablja tri osnovna stanja uporabniškega vmesnika:

- `Loading`: podatki se pridobivajo.
- `Success`: podatki so uspešno pridobljeni iz oddaljenega vira ali lokalnega predpomnilnika.
- `Error`: pri pridobivanju ali obdelavi podatkov je prišlo do napake.

Stanje `Success` vsebuje tudi vrednost `offline`, ki določa, ali prikazani podatki izvirajo iz lokalnega predpomnilnika zaradi neuspešne omrežne zahteve.

#### Podatkovna plast

Podatkovna plast omogoča dostop do podatkov prek repozitorijev.

| Repozitorij | Odgovornost |
|---|---|
| AuthRepository | Avtentikacija in upravljanje uporabniških računov. |
| ServiceRepository | Pridobivanje, predpomnjenje, dodajanje in urejanje športnih storitev. |
| BookingRepository | Izvajanje operacij nad rezervacijami in termini. |
| ReviewRepository | Izvajanje operacij nad ocenami športnih storitev. |

Repozitoriji uporabljajo podatkovne prenosne objekte (DTO), ki predstavljajo strukturo podatkov, izmenjanih z oddaljenim strežnikom.

#### Oddaljeni podatkovni vir

| Komponenta | Odgovornost |
|---|---|
| ApiClient | Konfiguracija Retrofit, OkHttp in pretvorbe podatkov JSON. |
| FitGridApi | Definicije operacij REST API-ja. |
| AuthInterceptor | Dodajanje avtentikacijskega žetona zahtevam in obravnava odgovora HTTP 401. |
| ApiErrorMapper | Pretvorba napak API-ja v uporabniška sporočila. |
| DTO | Predstavitev zahtev in odgovorov oddaljenega strežnika. |

`AuthInterceptor` pred pošiljanjem zahteve pridobi lokalno shranjeni žeton. Če je žeton na voljo, ga doda v glavo `Authorization: Bearer`.

Če strežnik vrne odgovor HTTP 401 in je bil zahtevi dodan žeton, aplikacija odstrani lokalni žeton, če se ta še vedno ujema z žetonom, uporabljenim pri neuspešni zahtevi.

#### Lokalni podatkovni viri

| Komponenta | Odgovornost |
|---|---|
| FitGridDatabase | Definicija lokalne podatkovne baze Room. |
| ServiceCacheDao | Branje in zapis predpomnjene športne ponudbe. |
| ServiceCache | Serializacija in deserializacija športne ponudbe ter dostop do lokalne baze. |
| SecureTokenStore | Šifriranje, dešifriranje, shranjevanje in odstranjevanje avtentikacijskega žetona. |
| SharedPreferences | Shranjevanje zgodovine nedavno izbranih športnih storitev. |
| Android Keystore | Zaščita kriptografskega ključa za šifriranje žetona. |

#### Organizacija izvorne kode

```text
app/src/main/java/com/example/fitgrid/
├── MainActivity.kt
├── data/
│   ├── AuthRepository.kt
│   ├── BookingRepository.kt
│   ├── ReviewRepository.kt
│   ├── ServiceRepository.kt
│   ├── local/
│   │   ├── FitGridDatabase.kt
│   │   ├── SecureTokenStore.kt
│   │   └── ServiceCache.kt
│   └── remote/
│       ├── ApiClient.kt
│       ├── ApiErrorMapper.kt
│       ├── AuthInterceptor.kt
│       ├── FitGridApi.kt
│       └── DTO razredi
└── ui/
    ├── auth/
    ├── bookings/
    ├── components/
    ├── profile/
    ├── reviews/
    ├── services/
    └── theme/
```

Takšna organizacija omogoča ločeno spreminjanje uporabniškega vmesnika, upravljanja stanja, dostopa do oddaljenih podatkov in lokalne hrambe.

---

## 6. Podatkovni model

FitGrid Mobile uporablja kombinacijo oddaljene in lokalne hrambe podatkov. Oddaljeni informacijski sistem FitGrid predstavlja glavni vir poslovnih podatkov, lokalne shrambe pa omogočajo predpomnjenje športne ponudbe, varno upravljanje uporabniške seje in shranjevanje zgodovine ogledov.

### 6.1 Oddaljeni podatkovni model

Oddaljeni podatkovni model sestavlja šest ključnih poslovnih entitet. Mobilna aplikacija do njih dostopa prek REST API-ja in jih predstavlja s podatkovnimi prenosnimi objekti (DTO).

Oznaka obveznosti v tabelah atributov temelji na
podatkovnih tipih Kotlin DTO-razredov. Natančno obveznost
polj v zahtevah in odgovorih REST API-ja določa
OpenAPI specifikacija.

#### ER-diagram

```mermaid
erDiagram
    USER ||--o{ VENUE : upravlja
    USER ||--o{ SERVICE : ponuja
    VENUE ||--o{ SERVICE : gosti
    USER ||--o{ BOOKING : ustvari
    USER ||--o{ REVIEW : odda
    SERVICE ||--o{ TIME_SLOT : vsebuje
    SERVICE ||--o{ REVIEW : prejme
    TIME_SLOT ||--o{ BOOKING : vkljucuje

    USER {
        int id PK
        string fullName
        string email
        string phone
        string role
        boolean isActive
        string createdAt
    }

    VENUE {
        int id PK
        int ownerId FK
        string name
        string location
    }

    SERVICE {
        int id PK
        int ownerId FK
        int venueId FK
        string title
        string serviceType
        string sport
        double pricePerSlot
        int maxCapacity
        string description
    }

    TIME_SLOT {
        int id PK
        int serviceId FK
        string startTime
        string endTime
    }

    BOOKING {
        int id PK
        int userId FK
        int timeSlotId FK
        int participantCount
        string paymentMethod
        string paymentStatus
        string bookingStatus
        string bookedAt
        string cancelledBy
        string cancellationReason
        string invoiceReceivedAt
    }

    REVIEW {
        int id PK
        int userId FK
        int serviceId FK
        int rating
        string comment
        string createdAt
    }
```

Diagram prikazuje poslovne entitete in njihove povezave. Imena atributov so prilagojena podatkovnemu modelu mobilnega odjemalca. Izpeljani podatki in dodatna polja odgovorov API-ja so opisani v pripadajočih tabelah atributov.

#### Uporabnik (UserDto)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Enolični identifikator uporabnika. |
| fullName | String | Da | Ime in priimek uporabnika. |
| email | String | Da | E-poštni naslov uporabniškega računa. |
| phone | String | Ne | Telefonska številka uporabnika. |
| role | String | Da | Uporabniška vloga. |
| isActive | Boolean | Da | Podatek o aktivnosti uporabniškega računa. |
| createdAt | String | Da | Datum in čas ustvarjanja računa. |

Geslo se posreduje strežniku v objektih `RegisterDto` in `LoginDto`, vendar ni del objekta `UserDto`.

**Hramba:** strežniška podatkovna baza.

#### Športni objekt (VenueDto)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Enolični identifikator športnega objekta. |
| ownerId | Int | Da | Identifikator lastnika objekta. |
| name | String | Da | Naziv športnega objekta. |
| location | String | Da | Lokacija športnega objekta. |

**Hramba:** strežniška podatkovna baza.

#### Športna storitev (ServiceDto)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Enolični identifikator športne storitve. |
| ownerId | Int | Da | Identifikator ponudnika. |
| title | String | Da | Naziv športne storitve. |
| serviceType | String | Da | Tip športne storitve. |
| sport | String | Da | Vrsta športa oziroma aktivnosti. |
| venueId | Int | Da | Identifikator športnega objekta. |
| venueName | String | Da | Naziv pripadajočega športnega objekta. |
| location | String | Da | Lokacija izvajanja storitve. |
| pricePerSlot | Double | Da | Cena posameznega termina. |
| maxCapacity | Int | Da | Največje število udeležencev. |
| description | String | Ne | Opis športne storitve. |
| averageRating | Double | Ne | Povprečna ocena storitve. |
| reviewCount | Int | Da | Število oddanih ocen storitve. |

Pri ustvarjanju in urejanju športnih storitev se uporablja objekt `ServiceInputDto`, v katerem je cena predstavljena s tipom `BigDecimal`.

Podatki `venueName`, `location`, `averageRating` in `reviewCount` so vključeni v odgovor API-ja za prikaz in obdelavo športne ponudbe.

**Hramba:** strežniška podatkovna baza in lokalni predpomnilnik Room. Glavni vir podatkov je strežnik.

#### Termin (TimeSlotDto)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Enolični identifikator termina. |
| serviceId | Int | Da | Identifikator športne storitve. |
| startTime | String | Da | Datum in čas začetka termina. |
| endTime | String | Da | Datum in čas zaključka termina. |
| availableSpots | Int | Ne | Število razpoložljivih mest, kadar je podatek vključen v odgovor. |

Pri ustvarjanju termina se uporablja objekt `TimeSlotInputDto`, ki vsebuje `startTime` in `endTime`.

**Hramba:** strežniška podatkovna baza.

#### Rezervacija (BookingDto)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Enolični identifikator rezervacije. |
| userId | Int | Da | Identifikator uporabnika, ki je ustvaril rezervacijo. |
| timeSlotId | Int | Da | Identifikator rezerviranega termina. |
| participantCount | Int | Da | Število udeležencev rezervacije. |
| paymentMethod | String | Da | Izbrani način plačila. |
| paymentStatus | String | Da | Trenutno stanje plačila. |
| bookingStatus | String | Da | Trenutno stanje rezervacije. |
| bookedAt | String | Da | Datum in čas ustvarjanja rezervacije. |
| cancelledBy | String | Ne | Podatek o tem, kdo je preklical rezervacijo. |
| cancellationReason | String | Ne | Razlog preklica rezervacije. |
| invoiceReceivedAt | String | Ne | Datum in čas prejema računa. |
| timeSlot | TimeSlotDto | Ne | Vgnezdeni podatki rezerviranega termina. |

Pri ustvarjanju rezervacije se uporablja objekt `BookingInputDto`, ki vsebuje identifikator termina, število udeležencev in način plačila.

Objekt `CancellationInputDto` omogoča posredovanje neobveznega razloga preklica.

Objekt `BookingPaymentUpdateDto` omogoča posodabljanje podatka o prejemu računa oziroma stanja plačila.

Aplikacija evidentira podatke o plačilih, vendar neposredno ne izvaja finančnih transakcij.

**Hramba:** strežniška podatkovna baza.

#### Ocena (ReviewDto)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Enolični identifikator ocene. |
| userId | Int | Da | Identifikator avtorja ocene. |
| serviceId | Int | Da | Identifikator ocenjene športne storitve. |
| author | String | Da | Prikazno ime avtorja ocene. |
| rating | Int | Da | Številčna vrednost ocene. |
| comment | String | Ne | Besedilni komentar uporabnika. |
| createdAt | String | Da | Datum in čas oddaje ocene. |

Za posredovanje ocene strežniku se uporablja objekt `ReviewInputDto`, ki vsebuje številčno oceno in neobvezni komentar.

**Hramba:** strežniška podatkovna baza.

#### Avtentikacijski podatki

Poleg poslovnih entitet aplikacija uporablja objekt `AuthTokenDto`.

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| accessToken | String | Da | Dostopni žeton uporabniške seje. |
| tokenType | String | Da | Tip dostopnega žetona. |
| expiresIn | Int | Da | Podatek o časovni veljavnosti žetona. |

Mobilna aplikacija dostopni žeton trajno shranjuje v šifrirani lokalni shrambi, opisani v poglavju 6.3.

#### Strani rezultatov

Pri pridobivanju športnih storitev, terminov, rezervacij in ocen API uporablja strani rezultatov.

Podatkovni objekti `ServicePageDto`, `TimeSlotPageDto`, `BookingPageDto` in `ReviewPageDto` imajo enotno strukturo:

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| page | Int | Da | Številka trenutne strani. |
| pageSize | Int | Da | Velikost strani rezultatov. |
| totalItems | Int | Da | Skupno število rezultatov. |
| totalPages | Int | Da | Skupno število strani. |
| items | List | Da | Seznam objektov ustreznega podatkovnega tipa. |

Strani rezultatov omogočajo pridobivanje večjih količin podatkov z več zaporednimi zahtevami API-ja.

#### Poslovne povezave

| Povezava | Kardinalnost | Opis |
|---|---|---|
| User – Venue | 1:N | Lastnik lahko upravlja več športnih objektov. |
| User – Service | 1:N | Ponudnik lahko ponuja več športnih storitev. |
| Venue – Service | 1:N | Na športnem objektu se lahko izvaja več športnih storitev. |
| Service – TimeSlot | 1:N | Športna storitev lahko vsebuje več terminov. |
| User – Booking | 1:N | Uporabnik lahko ustvari več rezervacij. |
| TimeSlot – Booking | 1:N | Termin je lahko povezan z več rezervacijami ob upoštevanju poslovnih omejitev. |
| User – Review | 1:N | Uporabnik lahko odda ocene različnih športnih storitev. |
| Service – Review | 1:N | Športna storitev lahko prejme več ocen. |

Poslovna pravila, omejitve kapacitete, dovoljene spremembe stanj in pravice dostopa preverja zaledni sistem.

### 6.2 Lokalna podatkovna baza Room

Mobilna aplikacija uporablja lokalno relacijsko podatkovno bazo Room, ki temelji na SQLite.

| Lastnost | Vrednost |
|---|---|
| Ime podatkovne baze | `fitgrid_cache.db` |
| Razred podatkovne baze | `FitGridDatabase` |
| Različica sheme | 1 |
| Število entitet | 1 |
| Podatkovni dostop | `ServiceCacheDao` |
| Upravljanje predpomnilnika | `ServiceCache` |

#### ER-diagram lokalne podatkovne baze

```mermaid
erDiagram
    SERVICE_CACHE {
        int id PK
        string servicesJson
        long updatedAt
    }
```

#### Entiteta ServiceCacheEntity

Entiteta predstavlja lokalno kopijo zadnje uspešno pridobljene športne ponudbe.

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | Da | Primarni ključ s privzeto vrednostjo 1. |
| servicesJson | String | Da | Seznam športnih storitev, serializiran v format JSON. |
| updatedAt | Long | Da | Čas zadnje posodobitve predpomnilnika v milisekundah od začetka Unix epohe. |

Podatkovna baza vsebuje tabelo `service_cache`.

Pri vsakem uspešnem shranjevanju nove športne ponudbe se obstoječi zapis z identifikatorjem 1 nadomesti z novim zapisom.

Za serializacijo in deserializacijo se uporablja knjižnica Gson.

#### Primer lokalnega zapisa

Naslednji primer prikazuje strukturo predpomnilniškega zapisa. Vrednosti so ilustrativne, seznam atributov posamezne storitve pa je skrajšan.

```json
{
  "id": 1,
  "servicesJson": "[{\"id\":42,\"title\":\"Teniško igrišče\",\"pricePerSlot\":20.0}]",
  "updatedAt": 1798398000000
}
```

Atribut `servicesJson` vsebuje besedilni zapis JSON, ne ločene relacijske tabele športnih storitev.

#### Dostop do podatkov

| Operacija | Metoda | Opis |
|---|---|---|
| Branje predpomnilnika | `getCache()` | Pridobi zapis z identifikatorjem 1. |
| Zapis predpomnilnika | `saveCache()` | Vstavi oziroma nadomesti obstoječi zapis. |
| Serializacija | `ServiceCache.save()` | Pretvori seznam storitev v JSON in ga shrani. |
| Deserializacija | `ServiceCache.read()` | Pretvori shranjeni JSON nazaj v seznam objektov ServiceDto. |

**Hramba:** lokalno na napravi.

### 6.3 Lokalna shramba uporabniške seje

Za shranjevanje avtentikacijskega žetona aplikacija uporablja DataStore Preferences.

| Lastnost | Vrednost |
|---|---|
| Ime shrambe | `fitgrid_session` |
| Razred | `SecureTokenStore` |
| Kriptografska knjižnica | Google Tink |
| Algoritem šifriranja | AES-256-GCM |
| Hramba kriptografskega ključa | Android Keystore |

#### Podatkovna struktura DataStore

| Ključ | Tip | Obvezen | Opis |
|---|---|---|---|
| encrypted_access_token | String | Ne | Šifrirani avtentikacijski žeton, kodiran v Base64. |

Primer logične predstavitve vsebine shrambe:

```json
{
  "encrypted_access_token": "BASE64_ENCRYPTED_TOKEN"
}
```

Prikazana vrednost je nadomestni zapis in ne predstavlja dejanskega avtentikacijskega žetona.

Kriptografski ključ ni shranjen skupaj z žetonom v DataStore, temveč v sistemski shrambi Android Keystore.

| Lastnost ključa | Vrednost |
|---|---|
| Oznaka ključa | `fitgrid_session_key` |
| Algoritem | AES-256-GCM |
| Povezani avtenticirani podatki | `fitgrid_access_token` |

Če žetona ni mogoče uspešno dešifrirati, se neveljavni zapis odstrani iz lokalne shrambe.

**Hramba:** izključno lokalno na napravi v okviru mobilnega odjemalca.

### 6.4 Lokalna zgodovina ogledov

Za shranjevanje nedavno izbranih športnih storitev aplikacija uporablja SharedPreferences.

| Lastnost | Vrednost |
|---|---|
| Ime shrambe | `fitgrid_recent` |
| Način dostopa | Context.MODE_PRIVATE |
| Največje število storitev na uporabnika oziroma gosta | 10 |
| Oblika zapisa | Niz identifikatorjev, ločenih z vejico |

Zgodovina je ločena glede na uporabniški identifikator. Za neprijavljenega uporabnika se uporablja poseben ključ.

| Ključ | Tip | Opis |
|---|---|---|
| recent_guest | String | Zgodovina ogledov neprijavljenega uporabnika. |
| recent_{userId} | String | Zgodovina ogledov uporabnika z določenim identifikatorjem. |

#### Primer podatkovne strukture

```json
{
  "recent_guest": "12,8,4",
  "recent_25": "42,15,8,19"
}
```

Identifikatorji so zapisani po vrstnem redu od nazadnje izbrane do najstarejše storitve.

Če uporabnik ponovno izbere že obiskano storitev, se njen identifikator premakne na začetek seznama. Podvojeni identifikatorji se odstranijo, seznam pa se omeji na največ deset elementov.

Zgodovina ne vsebuje celotnih podatkov športnih storitev. Vsebuje samo njihove identifikatorje, na podlagi katerih aplikacija poišče ustrezne storitve v trenutno prikazani ponudbi.

**Hramba:** lokalno na napravi.

### 6.5 Porazdelitev podatkov med lokalno in oddaljeno hrambo

| Podatki | Lokalna hramba | Oddaljena hramba | Glavni vir |
|---|---|---|---|
| Uporabniški računi | Ne trajno kot samostojna entiteta | Da | Strežnik |
| Športni objekti | Posamezni podatki znotraj predpomnjene ponudbe | Da | Strežnik |
| Športne storitve | Da, Room | Da | Strežnik |
| Termini | Brez namenske trajne lokalne shrambe | Da | Strežnik |
| Rezervacije | Brez namenske trajne lokalne shrambe | Da | Strežnik |
| Ocene | Brez namenske trajne lokalne shrambe posameznih ocen | Da | Strežnik |
| Avtentikacijski žeton | Da, šifrirana shramba DataStore | Izdaja in preverjanje na strežniku | Strežnik za veljavnost žetona |
| Kriptografski ključ | Da, Android Keystore | Ne | Android Keystore |
| Zgodovina ogledov | Da, SharedPreferences | Ne | Lokalna shramba |

### 6.6 Usklajevanje podatkov in obravnava konfliktov

Oddaljeni strežnik predstavlja glavni vir poslovnih podatkov. Lokalni predpomnilnik je kopija zadnje uspešno pridobljene športne ponudbe in se ob naslednjem uspešnem pridobivanju ter shranjevanju podatkov posodobi.

```mermaid
flowchart TD
    A["Zahteva za športno ponudbo"] --> B["FitGrid REST API"]
    B --> C{"Uspešna zahteva?"}
    C -->|Da| D["Pridobivanje vseh strani rezultatov"]
    D --> E["Odstranjevanje dvojnikov glede na ID"]
    E --> F["Posodobitev predpomnilnika Room"]
    F --> G["Prikaz svežih podatkov"]
    C -->|IOException| H{"Predpomnilnik obstaja?"}
    H -->|Da| I["Prikaz predpomnjene ponudbe"]
    H -->|Ne| J["Sporočilo o napaki"]
    C -->|HTTP napaka| K["Obravnava napake API-ja"]
```

Pri neuspešni omrežni zahtevi aplikacija poskuša prebrati lokalno predpomnjene podatke. Če so na voljo, jih prikaže skupaj s sporočilom:

»Ni internetne povezave. Prikazani so zadnji shranjeni podatki.«

Med prikazovanjem predpomnjene ponudbe se filtri ponastavijo, upravljanje športnih storitev pa je omejeno.

Če zapis predpomnilnika zaradi napake SQLite ni uspešen, aplikacija kljub temu omogoči prikaz svežih podatkov, pridobljenih s strežnika.

Aplikacija ne uporablja dvosmerne sinhronizacije poslovnih podatkov in ne shranjuje čakalne vrste sprememb za poznejšo oddajo. Ustvarjanje in spreminjanje rezervacij, ocen, terminov ter športnih storitev zahteva komunikacijo z oddaljenim sistemom.

Ob neskladju med predpomnjenimi in aktualnimi strežniškimi podatki imajo prednost podatki strežnika.

---

## 7. Zunanji vmesniki

FitGrid Mobile uporablja oddaljeni programski vmesnik FitGrid REST API za dostop do poslovnih podatkov in izvajanje operacij. Poleg oddaljenega vmesnika uporablja sistemske vmesnike Android za lokalno hrambo podatkov, zaščito avtentikacijskega žetona in omrežno komunikacijo.

### 7.1 FitGrid REST API

| Lastnost | Opis |
|---|---|
| **Namen** | Avtentikacija, dostop do športne ponudbe, upravljanje terminov, rezervacij, podatkov o plačilih in ocen. |
| **Dokumentacija** | [OpenAPI specifikacija](openapi.yaml) |
| **Gostovanje** | Microsoft Azure Container Apps |
| **Osnovni URL** | `https://fitgrid-app.graydune-90efbf3d.polandcentral.azurecontainerapps.io/` |
| **Komunikacijski protokol** | HTTPS |
| **Format podatkov** | JSON |
| **Avtentikacija** | Dostopni žeton v glavi Authorization: Bearer |
| **Knjižnice** | Retrofit, OkHttp, Gson |
| **Omejitve** | Mobilni odjemalec nima določene omejitve števila zahtev na minuto. Morebitne strežniške omejitve določa zaledni sistem. |

Mobilna aplikacija uporablja vmesnik `FitGridApi`, ki vsebuje deklaracije HTTP-metod, poti, parametrov zahtev in pripadajočih podatkovnih objektov.

#### Avtentikacija in uporabniški račun

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| POST | `/api/auth/register` | Registracija uporabnika | UserDto |
| POST | `/api/auth/login` | Prijava uporabnika | AuthTokenDto |
| GET | `/api/users/me` | Pridobivanje podatkov prijavljenega uporabnika | UserDto |

Pri registraciji aplikacija pošlje objekt `RegisterDto`, pri prijavi pa objekt `LoginDto`.

Po uspešni prijavi pridobi dostopni žeton, ki ga uporablja pri nadaljnjih avtenticiranih zahtevah.

#### Športne storitve

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| GET | `/api/services` | Pridobivanje športne ponudbe | ServicePageDto |
| GET | `/api/services/{id}` | Pridobivanje podrobnosti storitve | ServiceDto |
| POST | `/api/services` | Ustvarjanje športne storitve | ServiceDto |
| PUT | `/api/services/{id}` | Posodabljanje športne storitve | ServiceDto |

Pri pridobivanju seznama športnih storitev se uporablja parameter `page`, katerega privzeta vrednost je 1.

Pri ustvarjanju in posodabljanju storitve se v telesu zahteve posreduje objekt `ServiceInputDto`.

#### Športni objekti

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| GET | `/api/venues?mine=true` | Pridobivanje lastnih športnih objektov | List<VenueDto> |

Pridobljeni podatki se uporabljajo pri izbiri športnega objekta za ponudnikovo športno storitev.

#### Termini

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| GET | `/api/services/{serviceId}/time-slots` | Pridobivanje terminov športne storitve | TimeSlotPageDto |
| POST | `/api/services/{serviceId}/time-slots` | Ustvarjanje termina | TimeSlotDto |
| DELETE | `/api/time-slots/{id}` | Brisanje termina | Brez podatkovnega objekta |

Pri pridobivanju terminov se uporabljajo naslednji parametri:

| Parameter | Tip | Opis |
|---|---|---|
| serviceId | Int | Identifikator športne storitve v poti zahteve. |
| page | Int | Številka strani rezultatov; privzeta vrednost je 1. |
| from | String | Neobvezna začetna časovna meja. |
| to | String | Neobvezna končna časovna meja. |

Pri ustvarjanju termina aplikacija posreduje objekt `TimeSlotInputDto`.

#### Rezervacije

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| GET | `/api/bookings` | Pridobivanje lastnih rezervacij | BookingPageDto |
| GET | `/api/services/{serviceId}/bookings` | Pridobivanje rezervacij športne storitve | BookingPageDto |
| GET | `/api/bookings/{id}` | Pridobivanje posamezne rezervacije | BookingDto |
| POST | `/api/bookings` | Ustvarjanje rezervacije | BookingDto |
| POST | `/api/bookings/{id}/cancellation` | Preklic rezervacije | BookingDto |

Pri ustvarjanju rezervacije se posreduje objekt `BookingInputDto`, pri preklicu pa objekt `CancellationInputDto`.

#### Plačila in podatki o računih

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| PATCH | `/api/bookings/{id}` | Posodabljanje podatkov o plačilu oziroma prejemu računa | BookingDto |

Aplikacija pri posodabljanju uporabi objekt `BookingPaymentUpdateDto`, ki vsebuje naslednji neobvezni polji:

- `invoiceReceivedAt`: datum in čas prejema računa.
- `paymentStatus`: stanje plačila.

Operacija omogoča evidentiranje plačilnih podatkov. Ne predstavlja neposrednega izvajanja plačila ali vračila denarja prek zunanjega plačilnega sistema.

#### Ocene in komentarji

| Metoda | Pot | Namen | Odgovor |
|---|---|---|---|
| GET | `/api/services/{serviceId}/reviews` | Pridobivanje ocen športne storitve | ReviewPageDto |
| POST | `/api/services/{serviceId}/reviews` | Posredovanje ocene športne storitve | ReviewDto |

Za posredovanje ocene aplikacija uporablja objekt `ReviewInputDto`, ki vsebuje številčno oceno in neobvezni komentar.

### 7.2 Primeri komunikacije z REST API-jem

Vrednosti v naslednjih primerih so ilustrativne in ne predstavljajo dejanskih uporabniških računov ali veljavnih dostopnih žetonov.

#### Primer 1: Prijava uporabnika

**Zahteva:**

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "sportnik@example.com",
  "password": "<testno-geslo>"
}
```

**Odgovor:**

```json
{
  "accessToken": "<dostopni-zeton>",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

Aplikacija pretvori odgovor v objekt `AuthTokenDto` in dostopni žeton shrani prek komponente `SecureTokenStore`.

#### Primer 2: Pridobivanje podatkov prijavljenega uporabnika

**Zahteva:**

```http
GET /api/users/me
Authorization: Bearer <dostopni-zeton>
Accept: application/json
```

**Odgovor:**

```json
{
  "id": 25,
  "fullName": "Testni uporabnik",
  "email": "sportnik@example.com",
  "phone": null,
  "role": "athlete",
  "isActive": true,
  "createdAt": "2026-12-27T18:00:00Z"
}
```

Odgovor se pretvori v objekt `UserDto`. Podatek o uporabniški vlogi se uporablja pri prilagajanju navigacije in prikazanih funkcionalnosti.

#### Primer 3: Pridobivanje ponudnikovih športnih objektov

**Zahteva:**

```http
GET /api/venues?mine=true
Authorization: Bearer <dostopni-zeton>
Accept: application/json
```

**Odgovor:**

```json
[
  {
    "id": 8,
    "ownerId": 15,
    "name": "Športni center",
    "location": "Ljubljana"
  }
]
```

Mobilna aplikacija odgovor pretvori v seznam objektov `VenueDto`.

#### Primer 4: Pridobivanje športnih storitev

**Zahteva:**

```http
GET /api/services?page=1
Accept: application/json
```

**Odgovor:**

```json
{
  "page": 1,
  "pageSize": 20,
  "totalItems": 1,
  "totalPages": 1,
  "items": [
    {
      "id": 42,
      "ownerId": 15,
      "title": "Teniško igrišče",
      "serviceType": "<court>",
      "sport": "Tenis",
      "venueId": 8,
      "venueName": "Športni center",
      "location": "Ljubljana",
      "pricePerSlot": 20.0,
      "maxCapacity": 4,
      "description": "Najem teniškega igrišča.",
      "averageRating": 4.5,
      "reviewCount": 8
    }
  ]
}
```

Mobilna aplikacija najprej pridobi prvo stran rezultatov. Če obstaja več strani, jih pridobi zaporedno, združi rezultate in odstrani podvojene storitve glede na njihov identifikator.

Uspešno pridobljeni seznam shrani v lokalni predpomnilnik Room.

#### Primer 5: Ustvarjanje rezervacije

**Zahteva:**

```http
POST /api/bookings
Authorization: Bearer <dostopni-zeton>
Content-Type: application/json
```

```json
{
  "timeSlotId": 125,
  "participantCount": 2,
  "paymentMethod": "<invoice>"
}
```

**Odgovor:**

```json
{
  "id": 301,
  "userId": 25,
  "timeSlotId": 125,
  "participantCount": 2,
  "paymentMethod": "<invoice>",
  "paymentStatus": "<pending>",
  "bookingStatus": "<pending-payment>",
  "bookedAt": "2026-12-27T18:30:00Z",
  "cancelledBy": null,
  "cancellationReason": null,
  "invoiceReceivedAt": null,
  "timeSlot": {
    "id": 125,
    "serviceId": 42,
    "startTime": "2026-12-29T15:00:00Z",
    "endTime": "2026-12-29T16:00:00Z",
    "availableSpots": 2
  }
}
```

Odgovor se pretvori v objekt `BookingDto`. Natančne dovoljene vrednosti načina plačila, stanja plačila in stanja rezervacije določa OpenAPI pogodba.

### 7.3 Avtentikacija zahtev

Za dodajanje dostopnega žetona omrežnim zahtevam skrbi komponenta `AuthInterceptor`.

Pri zahtevah za prijavo in registracijo se predhodno shranjeni žeton ne dodaja.

Pri drugih zahtevah interceptor preveri, ali je lokalno shranjen dostopni žeton. Če obstaja, ga doda v glavo zahteve:

```http
Authorization: Bearer <dostopni-zeton>
```

Če žeton ni na voljo, se zahteva pošlje brez avtentikacijske glave.

Če strežnik vrne odgovor HTTP 401 in je bil zahtevi dodan žeton, interceptor odstrani lokalni žeton, kadar se ta še vedno ujema z žetonom, uporabljenim pri zahtevi.

Preverjanje ujemanja preprečuje, da bi neuspešna starejša zahteva odstranila novejši žeton.

### 7.4 Omrežne omejitve in obravnava napak

Aplikacija uporablja naslednje časovne omejitve omrežnih zahtev:

| Operacija | Časovna omejitev |
|---|---|
| Vzpostavljanje povezave | 30 sekund |
| Branje odgovora | 90 sekund |
| Pisanje podatkov | 30 sekund |
| Celotna omrežna zahteva | 120 sekund |

Samodejno ponavljanje zahtev ob napaki povezave je v konfiguraciji OkHttp onemogočeno z nastavitvijo `retryOnConnectionFailure(false)`.

#### Obravnava napak

| Vrsta napake | Obravnava |
|---|---|
| HTTP 4xx | Obravnava neuspešne zahteve prek mehanizma za preslikavo napak API-ja. |
| HTTP 401 | Če je bil zahtevi dodan dostopni žeton, se ustrezni lokalni žeton odstrani. |
| HTTP 5xx | Obravnava strežniške napake brez prikaza neuspešne operacije kot uspešne. |
| Prekoračitev časovne omejitve | Obravnava omrežne napake. |
| Ni internetne povezave | Pri pridobivanju športne ponudbe se poskusi prebrati lokalni predpomnilnik. |
| Predpomnilnik ni na voljo | Prikaže se obvestilo, da lokalno še ni shranjenih storitev. |
| Napaka branja predpomnilnika | Prikaže se sporočilo o neuspešnem branju predpomnjenih podatkov. |

Pri prikazu športne ponudbe se lokalni predpomnilnik uporabi ob napaki `IOException`. Napake HTTP se obravnavajo ločeno z uporabo komponente `ApiErrorMapper`.

#### Privzeta sporočila ob napakah HTTP

| HTTP status | Privzeto sporočilo |
|---|---|
| 400 | Zahteva ni veljavna. |
| 401 | Seja je potekla. Prijavite se znova. |
| 403 | Za to dejanje nimate dovoljenja. |
| 404 | Zahtevani vir ne obstaja. |
| 409 | Sprememba ni mogoča zaradi konflikta. |
| 422 | Preverite vnesene podatke. |
| 429 | Preveč zahtev. Poskusite pozneje. |
| 5xx | Napaka strežnika. |

Če odgovor API-ja vsebuje podrobnejši opis napake ali
napake posameznih polj, aplikacija uporabi ta sporočila.
Sicer prikaže privzeto sporočilo glede na HTTP status.

#### Struktura podatkov o napaki

Za predstavitev strukturiranih napak REST API-ja aplikacija vsebuje objekt `ProblemDetailsDto`.

| Atribut | Tip | Opis |
|---|---|---|
| type | String? | Tip oziroma identifikator napake. |
| title | String? | Kratek naslov napake. |
| status | Int? | Statusna koda HTTP. |
| detail | String? | Podrobnejši opis napake. |
| instance | String? | Identifikator oziroma pot posameznega primera napake. |
| errors | Map<String, List<String>>? | Dodatna sporočila o napakah posameznih polj. |

Vsa polja objekta omogočajo vrednost null.

### 7.5 API-ji naprave

Mobilna aplikacija uporablja sistemske vmesnike operacijskega sistema Android za omrežno komunikacijo, lokalno hrambo in zaščito avtentikacijskih podatkov.

| API oziroma sistemski vmesnik | Dovoljenje | Namen |
|---|---|---|
| Android omrežni vmesniki | INTERNET | Komunikacija z oddaljenim strežnikom. |
| Dostop do stanja omrežja | ACCESS_NETWORK_STATE | Omogoča pridobivanje informacij o stanju omrežne povezave. |
| Android Keystore | Brez posebnega uporabniškega dovoljenja | Hramba kriptografskega ključa AES-256-GCM. |
| SQLite prek Room | Brez posebnega uporabniškega dovoljenja | Lokalno predpomnjenje športne ponudbe. |
| DataStore Preferences | Brez posebnega uporabniškega dovoljenja | Hramba šifriranega dostopnega žetona. |
| SharedPreferences | Brez posebnega uporabniškega dovoljenja | Hramba zgodovine ogledov športnih storitev. |

Dovoljenji INTERNET in ACCESS_NETWORK_STATE sta deklarirani v datoteki `AndroidManifest.xml`. Med izvajanjem aplikacije ne zahtevata posebne potrditve uporabnika.

Aplikacija ne zahteva dovoljenj za uporabo kamere, mikrofona, stikov ali natančne lokacije naprave.

---

## 8. Dinamika

Dinamika aplikacije FitGrid Mobile prikazuje sodelovanje uporabnika, uporabniškega vmesnika, razredov ViewModel, repozitorijev, lokalnih podatkovnih virov in oddaljenega informacijskega sistema.

Sekvenčni diagrami prikazujejo ključne uporabniške postopke, diagrami stanj predstavljajo življenjski cikel poslovnih objektov, algoritmi pa opisujejo pomembna pravila lokalne obdelave podatkov.

### 8.1 Prijava uporabnika

Prijava uporabnika vključuje posredovanje prijavnih podatkov strežniku, pridobivanje dostopnega žetona, njegovo varno lokalno shranjevanje in pridobivanje podatkov prijavljenega uporabnika.

```mermaid
sequenceDiagram
    actor U as Uporabnik
    participant UI as LoginScreen
    participant VM as AuthViewModel
    participant R as AuthRepository
    participant API as FitGrid REST API
    participant S as SecureTokenStore

    U->>UI: Vnese e-pošto in geslo
    U->>UI: Potrdi prijavo
    UI->>VM: Zahteva za prijavo
    VM->>R: login(email, password)
    R->>API: POST /api/auth/login

    alt Uspešna avtentikacija
        API-->>R: AuthTokenDto
        R->>S: saveToken(accessToken)
        S->>S: Šifriranje in zapis v DataStore
        S-->>R: Žeton shranjen
        R-->>VM: Prijava uspešna
        VM->>R: getCurrentUser()
        R->>API: GET /api/users/me (Bearer token)

        alt Uporabniški podatki pridobljeni
            API-->>R: UserDto
            R-->>VM: Podatki uporabnika
            VM-->>UI: Prijavljeno stanje
            UI-->>U: Vmesnik glede na uporabniško vlogo
        else Pridobivanje uporabnika ni uspešno
            API-->>R: Napaka
            R-->>VM: Napaka pridobivanja podatkov
            VM-->>UI: Obravnava napake
        end

    else Napačni prijavni podatki
        API-->>R: HTTP napaka
        R-->>VM: Neuspešna prijava
        VM-->>UI: Sporočilo o napaki
        UI-->>U: Prijava ni uspešna

    else Omrežna napaka
        API--xR: Odgovor ni prejet
        R-->>VM: IOException
        VM-->>UI: Obravnava omrežne napake
    end
```

Dostopni žeton se po uspešni prijavi šifrira z algoritmom AES-256-GCM in shrani v DataStore. Kriptografski ključ je shranjen v Android Keystore.

**Pokriva:** US-02, US-15.

### 8.2 Ustvarjanje rezervacije športnega termina

Športnik izbere športno storitev, pregleda razpoložljive termine, določi število udeležencev in izbere način plačila.

Končno preverjanje razpoložljivosti termina in poslovnih pravil rezervacije poteka na strežniku.

```mermaid
sequenceDiagram
    actor U as Športnik
    participant UI as BookingScreen
    participant VM as BookingViewModel
    participant R as BookingRepository
    participant API as FitGrid REST API
    participant DB as Strežniška baza

    U->>UI: Odpre rezervacijo storitve
    UI->>VM: Zahteva za termine
    VM->>R: getServiceTimeSlots(serviceId)
    R->>API: GET /api/services/{serviceId}/time-slots
    API->>DB: Pridobi termine

    alt Termini uspešno pridobljeni
        DB-->>API: Podatki terminov
        API-->>R: TimeSlotPageDto
        R-->>VM: Seznam terminov
        VM-->>UI: Prikaz terminov

        U->>UI: Izbere termin
        U->>UI: Izbere število udeležencev
        U->>UI: Izbere način plačila
        U->>UI: Potrdi rezervacijo

        UI->>VM: Zahteva za rezervacijo
        VM->>R: createBooking()
        R->>API: POST /api/bookings (BookingInputDto)
        API->>DB: Preveri razpoložljivost in poslovna pravila

        alt Rezervacija je dovoljena
            API->>DB: Shrani rezervacijo
            DB-->>API: Shranjena rezervacija
            API-->>R: BookingDto
            R-->>VM: Uspešna rezervacija
            VM-->>UI: Prikaz rezultata
            UI-->>U: Rezervacija ustvarjena

        else Termin ni razpoložljiv ali zahteva ni veljavna
            API-->>R: HTTP napaka
            R-->>VM: Neuspešna rezervacija
            VM-->>UI: Sporočilo o napaki

        else Prekinjena omrežna povezava
            API--xR: Odgovor ni prejet
            R-->>VM: Omrežna napaka
            VM-->>UI: Rezultat rezervacije ni potrjen
        end

    else Napaka pri pridobivanju terminov
        API-->>R: Napaka
        R-->>VM: Neuspešno pridobivanje terminov
        VM-->>UI: Obravnava napake
    end
```

Aplikacija rezervacije ne označi kot uspešno ustvarjene, dokler ne prejme uspešnega odgovora strežnika.

Če je povezava prekinjena po oddaji zahteve, ni mogoče samo na podlagi omrežne napake ugotoviti, ali je strežnik rezervacijo že shranil. Dejansko stanje uporabnik preveri s ponovnim pridobivanjem svojih rezervacij.

**Pokriva:** US-08, US-09, US-10.

#### 8.2.1 Pridobivanje športne ponudbe in delovanje brez povezave

Mobilna aplikacija pridobiva športno ponudbo iz oddaljenega sistema. Uspešno pridobljene podatke shrani v lokalni predpomnilnik, ki ga uporabi ob neuspešni omrežni zahtevi.

```mermaid
sequenceDiagram
    actor U as Uporabnik
    participant UI as ServicesScreen
    participant VM as ServicesViewModel
    participant R as ServiceRepository
    participant API as FitGrid REST API
    participant C as ServiceCache
    participant DB as Room

    U->>UI: Odpre ponudbo ali izbere Osveži
    UI->>VM: refresh()
    VM-->>UI: Loading
    VM->>R: getServices()
    R->>API: GET /api/services?page=1

    alt Uspešno pridobivanje podatkov
        API-->>R: Prva stran rezultatov

        loop Preostale strani rezultatov
            R->>API: GET /api/services?page=n
            API-->>R: Naslednja stran
        end

        R->>R: Združi rezultate in odstrani dvojnike
        R->>C: save(services)
        C->>DB: Nadomesti zapis service_cache

        alt Predpomnilnik uspešno posodobljen
            DB-->>C: Zapis uspešen
            C-->>R: Shranjevanje zaključeno
        else SQLite napaka
            DB-->>C: Napaka zapisa
            C-->>R: SQLiteException
            R->>R: Nadaljuje s svežimi podatki
        end

        R-->>VM: Seznam športnih storitev
        VM->>VM: Uporabi aktivne filtre
        VM-->>UI: Success (offline=false)
        UI-->>U: Prikaz sveže ponudbe

    else IOException
        API--xR: Omrežna napaka
        R-->>VM: IOException
        VM->>R: getCachedServices()
        R->>C: read()
        C->>DB: Pridobi zapis z ID 1

        alt Predpomnilnik obstaja
            DB-->>C: Shranjeni podatki
            C-->>R: Seznam storitev
            R-->>VM: Predpomnjene storitve
            VM->>VM: Ponastavi filtre
            VM-->>UI: Success (offline=true)
            UI-->>U: Predpomnjena ponudba in opozorilo

        else Predpomnilnik ne obstaja ali branje ni uspešno
            DB-->>C: Ni zapisa oziroma napaka
            C-->>R: Prazna vrednost oziroma napaka
            R-->>VM: Predpomnilnik ni dostopen
            VM-->>UI: Error
            UI-->>U: Sporočilo o napaki
        end

    else HTTP napaka
        API-->>R: HTTP napaka
        R-->>VM: HttpException
        VM->>VM: ApiErrorMapper
        VM-->>UI: Error
    end
```

Med prikazovanjem predpomnjene ponudbe aplikacija onemogoči uporabo filtrov in kategorij ter omeji operacije, ki zahtevajo aktualne podatke s strežnika.

**Pokriva:** US-04, US-05, US-06, NFR-10, NFR-11.

#### 8.2.2 Evidentiranje plačila

Ponudnik športnih storitev lahko evidentira prejem računa, plačilo ali simulirano vračilo denarja. Mobilna aplikacija posreduje zahtevano spremembo strežniku.

```mermaid
sequenceDiagram
    actor O as Ponudnik
    participant UI as ManageBookingsScreen
    participant VM as ManageBookingsViewModel
    participant R as BookingRepository
    participant API as FitGrid REST API
    participant DB as Strežniška baza

    O->>UI: Izbere rezervacijo
    O->>UI: Potrdi evidentiranje plačila
    UI->>VM: Zahteva za spremembo
    VM->>R: recordPayment(bookingId)
    R->>API: PATCH /api/bookings/{id}
    Note over R,API: paymentStatus = paid
    API->>DB: Preveri pravice in trenutno stanje

    alt Sprememba je dovoljena
        API->>DB: Posodobi podatke rezervacije
        DB-->>API: Posodobljeni podatki
        API-->>R: BookingDto
        R-->>VM: Uspešna sprememba
        VM-->>UI: Posodobljeno stanje
        UI-->>O: Prikaz rezultata
    else Sprememba ni dovoljena
        API-->>R: HTTP napaka
        R-->>VM: Neuspešna sprememba
        VM-->>UI: Sporočilo o napaki
    else Omrežna napaka
        API--xR: Odgovor ni prejet
        R-->>VM: Omrežna napaka
        VM-->>UI: Rezultat spremembe ni potrjen
    end
```

Za evidentiranje prejema računa se uporablja metoda `recordInvoiceReceipt()`, za evidentiranje simuliranega vračila pa metoda `recordRefund()`. Obe uporabljata isto operacijo PATCH z različnimi podatki v telesu zahteve.

**Pokriva:** US-19, US-23.

### 8.3 Stanja

#### 8.3.1 Stanja rezervacije

Rezervacija ima tri možna stanja, določena v OpenAPI pogodbi.

| Stanje | Pomen |
|---|---|
| pending_payment | Rezervacija čaka na plačilo. |
| confirmed | Rezervacija je potrjena. |
| cancelled | Rezervacija je preklicana. |

```mermaid
stateDiagram-v2
    state "Čakanje na plačilo" as pending_payment
    state "Potrjena" as confirmed
    state "Preklicana" as cancelled

    [*] --> pending_payment : Ustvarjanje rezervacije s čakanjem na plačilo
    pending_payment --> confirmed : Potrditev plačila
    pending_payment --> cancelled : Dovoljen preklic
    confirmed --> cancelled : Dovoljen preklic
```

Diagram prikazuje osnovni življenjski cikel rezervacije. Začetno stanje in dovoljene prehode določa strežnik glede na poslovna pravila.

Preklic lahko izvede športnik ali ponudnik z ustreznimi pravicami. Pri preklicu, ki ga izvede ponudnik, je razlog preklica obvezen.

Preklicana rezervacija ostane shranjena v zgodovini rezervacij.

#### 8.3.2 Stanja plačila

Stanje plačila je ločeno od stanja rezervacije.

| Stanje | Pomen |
|---|---|
| pending | Plačilo še ni evidentirano. |
| paid | Plačilo je evidentirano. |
| refunded | Simulirano vračilo denarja je evidentirano. |

```mermaid
stateDiagram-v2
    state "Čakanje na plačilo" as pending
    state "Plačano" as paid
    state "Vrnjeno" as refunded

    [*] --> pending
    pending --> paid : Dovoljena potrditev plačila
    paid --> refunded : Dovoljeno evidentiranje vračila
```

Ponudnik lahko zahteva spremembo stanja plačila na `paid` ali `refunded`. Dopustnost prehoda preverja zaledni sistem.

Evidentiranje prejema računa predstavlja posodobitev atributa `invoiceReceivedAt` in ne samostojnega stanja plačila.

#### 8.3.3 Stanja uporabniškega vmesnika pri prikazu ponudbe

Razred `ServicesViewModel` upravlja stanje prikaza športne ponudbe.

```mermaid
stateDiagram-v2
    state "Nalaganje" as Loading
    state "Uspešno - sveži podatki" as Online
    state "Uspešno - predpomnjeni podatki" as Offline
    state "Napaka" as Error

    [*] --> Loading

    Loading --> Online : Uspešen odgovor API-ja
    Loading --> Offline : IOException in dostopen predpomnilnik
    Loading --> Error : HTTP napaka ali nedostopen predpomnilnik

    Online --> Online : Iskanje ali filtriranje
    Online --> Loading : Osvežitev
    Offline --> Loading : Osvežitev
    Error --> Loading : Ponovni poskus
```

Stanje `Success` je v izvorni kodi predstavljeno z objektom, ki vsebuje seznam športnih storitev in logično vrednost `offline`.

### 8.4 Algoritmi

#### 8.4.1 Pridobivanje vseh strani rezultatov

**Implementacija:** `ServiceRepository`, `BookingRepository`, `ReviewRepository`.

**Vhod:**

- Prva stran rezultatov API-ja.
- Skupno število strani `totalPages` tipa Int.
- Seznami objektov z enoličnimi identifikatorji.

**Izhod:** seznam različnih objektov brez podvojenih identifikatorjev.

**Pravilo:**

```text
prvaStran = pridobiStran(1)
rezultati = prvaStran.items

za vsako stran od 2 do prvaStran.totalPages:
    naslednjaStran = pridobiStran(stran)
    dodaj naslednjaStran.items v rezultate

vrni rezultate brez podvojenih ID-jev
```

Pri športnih storitvah se končni seznam shrani v lokalni predpomnilnik Room.

**Robni primeri:**

- Če obstaja samo ena stran, dodatne zahteve niso potrebne.
- Če je seznam prazen, se vrne prazen seznam.
- Če se identifikator ponovi, se ohrani prvi pojav.
- Če pridobivanje katere koli strani ni uspešno, se napaka posreduje klicatelju.

**Primer:**

```text
Stran 1: [1, 2, 3]
Stran 2: [3, 4, 5]
Stran 3: [5, 6]

Rezultat: [1, 2, 3, 4, 5, 6]
```

#### 8.4.2 Besedilno iskanje in filtriranje športnih storitev

**Implementacija:** `ServicesViewModel`.

**Vhod:**

- Seznam športnih storitev.
- Iskalni niz.
- Izbrani šport.
- Izbrana lokacija.
- Izbrani tip športne storitve.
- Najnižja in najvišja cena termina.

**Izhod:** seznam športnih storitev, ki ustrezajo vsem aktivnim kriterijem.

Pred primerjanjem besedila se iskalni niz in primerjana besedilna polja normalizirajo.

Normalizacija vključuje:

1. Pretvorbo Unicode v obliko NFD.
2. Odstranitev diakritičnih znakov.
3. Pretvorbo v male črke.
4. Odstranitev začetnih in končnih presledkov.

Besedilno iskanje se izvaja po nazivu storitve, športu, lokaciji in nazivu športnega objekta.

**Pravilo:**

```text
query = normaliziraj(iskalniNiz)

za vsako storitev:

    ustrezaIskanju =
        query je prazen ALI
        naziv vsebuje query ALI
        šport vsebuje query ALI
        lokacija vsebuje query ALI
        naziv objekta vsebuje query

    ustrezaŠportu =
        šport ni izbran ALI šport storitve je enak izbranemu

    ustrezaLokaciji =
        lokacija ni izbrana ALI lokaciji se ujemata

    ustrezaTipu =
        tip ni izbran ALI tipa storitve se ujemata

    ustrezaNajnižjiCeni =
        najnižja cena ni določena ALI
        cena storitve >= najnižja cena

    ustrezaNajvišjiCeni =
        najvišja cena ni določena ALI
        cena storitve <= najvišja cena

    če so izpolnjeni vsi pogoji:
        dodaj storitev v rezultate
```

**Validacija cen:**

- Decimalna vejica se pretvori v decimalno piko.
- Cena mora biti veljavno končno število.
- Cena ne sme biti negativna.
- Najnižja cena ne sme presegati najvišje cene.

**Robni primeri:**

- Prazen iskalni niz ne omejuje rezultatov.
- Neveljavna cena povzroči prikaz sporočila o napaki.
- Če nobena storitev ne ustreza kriterijem, se prikaže prazen seznam.
- Filtriranje med prikazovanjem predpomnjenih podatkov ni omogočeno.

**Primer:**

| Storitev | Lokacija | Cena termina |
|---|---|---|
| Teniško igrišče | Ljubljana | 20 EUR |
| Teniška dvorana | Maribor | 30 EUR |
| Pilates | Ljubljana | 15 EUR |

Vhodni iskalni niz: `tenisko`.

Najvišja cena: 25 EUR.

Rezultat: Teniško igrišče, Ljubljana, 20 EUR.

Iskalni niz brez šumnikov ustreza nazivu, ki vsebuje šumnike.

#### 8.4.3 Upravljanje zgodovine ogledov

**Implementacija:** `ServicesScreen` v datoteki `MainActivity.kt`.

**Vhod:**

- ID izbrane športne storitve tipa Int.
- Obstoječi seznam največ desetih ID-jev.

**Izhod:** posodobljen seznam največ desetih različnih ID-jev.

**Pravilo:**

```text
zgodovina = [ID izbrane storitve] + obstoječa zgodovina

odstrani podvojene ID-je

obdrži prvih 10 elementov

shrani zgodovino v SharedPreferences
```

Zgodovina je shranjena ločeno za posameznega uporabnika oziroma gosta.

**Robni primeri:**

- Pri prazni zgodovini se ustvari seznam z enim elementom.
- Ponovno izbrana storitev se premakne na začetek seznama.
- Po preseženi omejitvi se najstarejši elementi odstranijo.
- Če storitve ni več v trenutni ponudbi, se ne prikaže med nedavno ogledanimi storitvami.

**Primer:**

```text
Obstoječa zgodovina: [12, 8, 4, 21]
Izbrana storitev: 4

Nova zgodovina: [4, 12, 8, 21]
```

#### 8.4.4 Razvrščanje športne ponudbe

**Implementacija:** `ServicesScreen`.

**Vhod:** seznam športnih storitev po uporabi aktivnih filtrov in izbrana kategorija prikaza.

**Izhod:** seznam storitev, prilagojen izbrani kategoriji.

| Kategorija | Pravilo |
|---|---|
| Vse | Prikaz osnovnega seznama brez dodatnega razvrščanja. |
| Priljubljeno | Prikaz storitev z najmanj eno oceno, razvrščenih po padajočem številu ocen. |
| Nedavno | Prikaz storitev iz lokalne zgodovine v vrstnem redu od nazadnje do najstarejše izbrane storitve. |
| Ugodno | Razvrščanje po naraščajoči ceni posameznega termina. |

**Robni primeri:**

- Kategorija Priljubljeno ni na voljo gostom.
- Če ni ocenjenih storitev, je rezultat kategorije Priljubljeno prazen.
- Če ni zgodovine ogledov, je rezultat kategorije Nedavno prazen.
- Pri prikazovanju predpomnjenih podatkov se uporablja kategorija Vse.
- Pri prikazovanju ponudnikovih lastnih storitev se dodatne kategorije ne uporabljajo.

**Primer:**

| Storitev | Cena | Število ocen |
|---|---:|---:|
| A | 20 EUR | 5 |
| B | 10 EUR | 0 |
| C | 15 EUR | 12 |

Rezultat kategorije Priljubljeno: C, A.

Rezultat kategorije Ugodno: B, C, A.

#### 8.4.5 Validacija ocene in komentarja

**Implementacija:** `ReviewRepository.createReview()`.

**Vhod:**

- Številčna ocena `rating` tipa Int.
- Neobvezni komentar `comment` tipa String.

**Izhod:** veljaven objekt `ReviewInputDto` ali napaka validacije.

**Pravilo:**

```text
če rating ni med 1 in 5:
    zavrni zahtevo

odstrani začetne in končne presledke komentarja

če je komentar prazen:
    comment = null

če komentar vsebuje več kot 2000 znakov:
    zavrni zahtevo

ustvari ReviewInputDto(rating, comment)

pošlji oceno strežniku
```

**Robni primeri:**

- Ocena 0 ali 6 ni dovoljena.
- Prazen komentar je dovoljen.
- Komentar z več kot 2000 znaki ni dovoljen.
- Komentar, sestavljen samo iz presledkov, se pretvori v vrednost null.

**Primer:**

```text
Vhod:
rating = 5
comment = "  Odlična vadba!  "

Izhod:
rating = 5
comment = "Odlična vadba!"
```

#### 8.4.6 Varno shranjevanje avtentikacijskega žetona

**Implementacija:** `SecureTokenStore`.

**Vhod:** dostopni žeton tipa String.

**Izhod:** šifrirani žeton v lokalni shrambi DataStore.

**Pravilo shranjevanja:**

```text
preveri, da žeton ni prazen

če kriptografski ključ ne obstaja:
    ustvari ključ AES-256-GCM v Android Keystore

pridobi kriptografski ključ

šifriraj žeton s povezanimi avtenticiranimi podatki

kodiraj šifrirano vrednost v Base64

shrani vrednost v DataStore
```

**Pravilo branja:**

```text
preberi šifrirano vrednost iz DataStore

če vrednost ne obstaja:
    vrni null

dekodiraj vrednost Base64

dešifriraj žeton s ključem Android Keystore

če je dešifriranje uspešno:
    vrni žeton

če pride do kriptografske napake ali neveljavne vrednosti:
    odstrani shranjeni žeton
    vrni null
```

Dostop do žetona je zaščiten z mehanizmom `Mutex`, ki preprečuje sočasno izvajanje kritičnih operacij nad shrambo.

**Robni primeri:**

- Prazen žeton ni dovoljen.
- Če žeton ni shranjen, metoda branja vrne null.
- Poškodovanega žetona ni mogoče uporabiti.
- Ob odjavi se žeton odstrani iz lokalne shrambe.
- Ob odgovoru HTTP 401 se odstrani samo žeton, ki se še vedno ujema z žetonom neuspešne zahteve.

**Primer:**

```text
Vhod: testni_dostopni_zeton
Obdelava: AES-256-GCM in Base64
Izhod: šifrirana vrednost v DataStore
```

Dejanski šifrirani zapis je odvisen od uporabljenega ključa in kriptografskih parametrov.

---

## 9. Sledljivost

Tabela sledljivosti povezuje funkcionalne zahteve aplikacije FitGrid Mobile z uporabniškimi zasloni, načinom preverjanja in stanjem izvedbe.

### 9.1 Sledljivost funkcionalnih zahtev

| Zgodba | Prioriteta | Zasloni | Preverjanje | Stanje |
|---|---|---|---|---|
| US-01 – Registracija | Must | Registracija | Uspešna registracija, podvojen e-poštni naslov in neujemanje gesel. | Narejeno |
| US-02 – Prijava | Must | Prijava | Pravilni in napačni prijavni podatki ter prijava brez povezave. | Narejeno |
| US-03 – Način za goste | Should | Prijava, Odkrij | Dostop do javne ponudbe in omejitev zaščitenih funkcionalnosti. | Narejeno |
| US-04 – Pregled ponudbe | Must | Odkrij | Prikaz športnih storitev in praznega seznama. | Narejeno |
| US-05 – Iskanje | Must | Odkrij | Iskanje obstoječih in neobstoječih storitev ter iskanje brez šumnikov. | Narejeno |
| US-06 – Filtriranje | Must | Odkrij, filtri | Filtriranje po športu, lokaciji, tipu storitve in ceni ter ponastavitev filtrov. | Narejeno |
| US-07 – Podrobnosti storitve | Must | Podrobnosti športne storitve | Prikaz podatkov izbrane storitve in obravnava nedostopne storitve. | Narejeno |
| US-08 – Pregled terminov | Must | Podrobnosti storitve, rezervacija | Prikaz razpoložljivih terminov in obravnava praznega seznama terminov. | Narejeno |
| US-09 – Rezervacija termina | Must | Rezervacija | Uspešna rezervacija, nedostopen termin in omrežna napaka. | Narejeno |
| US-10 – Lastne rezervacije | Must | Moje rezervacije | Prikaz lastnih rezervacij, prazen seznam in ločevanje podatkov uporabnikov. | Narejeno |
| US-11 – Preklic rezervacije | Must | Moje rezervacije | Dovoljen in nedovoljen preklic rezervacije. | Narejeno |
| US-12 – Pregled ocen | Should | Podrobnosti storitve, pregled ocen | Prikaz obstoječih ocen in storitev brez ocen. | Narejeno |
| US-13 – Oddaja ocene | Should | Oddaja ocene | Oddaja ocene, validacija vnosa in preverjanje pravice do ocenjevanja. | Narejeno |
| US-14 – Urejanje ocene | Could | Urejanje ocene | Spreminjanje lastne ocene in omejitev spreminjanja tujih ocen. | Narejeno |
| US-15 – Uporabniški profil | Should | Profil | Prikaz podatkov prijavljenega uporabnika. | Narejeno |
| US-16 – Odjava | Must | Profil | Zaključek uporabniške seje, odstranitev žetona in omejitev dostopa. | Narejeno |
| US-17 – Upravljanje storitev | Must | Ponudba, urejanje storitve | Shranjevanje veljavnih podatkov, validacija in preverjanje uporabniških pravic. | Narejeno |
| US-18 – Upravljanje terminov | Must | Ponudba, upravljanje terminov | Dodajanje termina in zavrnitev neveljavnega časovnega obdobja. | Narejeno |
| US-19 – Upravljanje rezervacij | Must | Upravljanje prejetih rezervacij | Prikaz rezervacij ponudnika ter dovoljene in nedovoljene spremembe. | Narejeno |
| US-20 – Nedavno ogledane storitve | Could | Odkrij | Prazna zgodovina, vrstni red, odstranjevanje dvojnikov in omejitev desetih storitev. | Narejeno |
| US-21 – Priljubljene storitve | Could | Odkrij | Razvrščanje po številu ocen in izključitev storitev brez ocen. | Narejeno |
| US-22 – Cenovno ugodne storitve | Should | Odkrij | Razvrščanje po naraščajoči ceni in prazna ponudba. | Narejeno |
| US-23 – Evidentiranje plačil in vračil | Should | Upravljanje prejetih rezervacij | Evidentiranje prejema računa, plačila, simuliranega vračila in nedovoljenih sprememb. | Narejeno |

### 9.2 Sledljivost nefunkcionalnih zahtev

| Zahteva | Področje | Način preverjanja |
|---|---|---|
| NFR-01–NFR-03 | Zmogljivost | Meritve odzivnosti, časa prikaza podatkov in prehodov med zasloni na emulatorju. |
| NFR-04, NFR-22 | Omrežna varnost | Pregled konfiguracije HTTPS in prepovedi nešifriranega prometa. |
| NFR-05, NFR-20 | Varna lokalna hramba | Pregled SecureTokenStore, DataStore, Android Keystore in nastavitev varnostnega kopiranja. |
| NFR-06–NFR-08 | Avtentikacija in avtorizacija | Preverjanje dostopa z različnimi uporabniškimi vlogami, neveljavnim žetonom in po odjavi. |
| NFR-09 | Zasebnost avtentikacijskih podatkov | Pregled izvorne kode in dnevniških zapisov Logcat. |
| NFR-10–NFR-12 | Zanesljivost | Simulacija izgube internetne povezave, prikaz predpomnilnika in obravnava neuspešnih zahtev. |
| NFR-13 | Obstojnost podatkov | Preverjanje dostopnosti testnega računa in rezervacij po ponovnem zagonu ter nadzorovani namestitvi zalednega sistema. |
| NFR-14 | Združljivost | Pregled minSdk in zagon na podprti različici Androida. |
| NFR-15 | Uporabnost | Pregled slovenskih besedil uporabniškega vmesnika. |
| NFR-16–NFR-17 | Dostopnost | Preverjanje velikosti dotikalnih površin in kontrastnih razmerij. |
| NFR-18 | Vzdrževanje | Pregled organizacije izvorne kode in programskih plasti. |
| NFR-19 | Zasebnost in dovoljenja | Pregled dovoljenj v AndroidManifest.xml. |
| NFR-21 | Omrežne časovne omejitve | Pregled konfiguracije OkHttpClient. |

### 9.3 Način preverjanja

Preverjanje aplikacije temelji na uporabniških scenarijih Given / When / Then, opredeljenih v poglavju 2, ročnem testiranju na Android emulatorju in pregledu izvorne kode.

Preverjanje vključuje uspešne uporabniške scenarije, neveljavne vnose, robne primere, omejitve uporabniških vlog, obravnavo omrežnih napak in delovanje lokalne hrambe.

---

## 10. Zgodovina sprememb

| Različica | Datum | Spremembe |
|---|---|---|
| 0.1 | 27. 12. 2026 | Prva različica funkcionalne specifikacije, opredelitev namena, uporabnikov in obsega aplikacije. |
| 0.2 | 27. 12. 2026 | Opredelitev funkcionalnih in nefunkcionalnih zahtev. |
| 0.3 | 27. 12. 2026 | Dokumentiranje uporabniškega vmesnika, navigacije in arhitekture mobilne aplikacije. |
| 0.4 | 27. 12. 2026 | Dopolnitev podatkovnega modela, zunanjih vmesnikov, sekvenčnih diagramov, diagramov stanj in algoritmov na podlagi pregleda izvorne kode. |
| 0.5 | 27. 12. 2026 | Priprava tabel sledljivosti funkcionalnih in nefunkcionalnih zahtev. |