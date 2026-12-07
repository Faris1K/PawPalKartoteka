# PawPal Kartoteka — Projekat 1 (PUJ)

Desktop aplikacija rađena u **Java 11** i **Java Swing** uz **MongoDB** bazu podataka za evidenciju pasa u skloništu *PawPal*.

## Tehnologije i okruženje
- **Jezik / JDK:** Java 11 (Amazon Corretto)
- **GUI:** Java Swing (`PawPalForm.form`, `PawPalForm.java`, `Main.java`)
- **Baza podataka:** MongoDB Server (lokalno na `mongodb://localhost:27017`)
- **Java Driver:** `mongodb-driver-sync` (4.11.0)
- **IDE:** IntelliJ IDEA Community Edition

## Struktura projekta
- `src/pawpal/MongoDBConnection.java` — Singleton konekcija na lokalni MongoDB server i bazu.
- `src/pawpal/Dog.java` — Model podatka koji predstavlja psa i konverziju u/iz BSON/MongoDB dokumenta.
- `src/pawpal/DogManager.java` — CRUD operacije, automatski upis početnih podataka, udomljavanje i export izvještaja.
- `src/pawpal/PawPalForm.form` & `PawPalForm.java` — Korisnički interfejs (forma, padajući popisi, dugmad i tabela).
- `src/pawpal/Main.java` — Pokretanje glavnog `JFrame` prozora.

## Glavne funkcionalnosti
1. **Početni podaci:** Pri prvom pokretanju automatski se upisuju četiri početna psa (*Rex*, *Luna*, *Boris*, *Zara*) ako je kolekcija prazna.
2. **Prikaz i upis (`Upiši psa`):** Unos imena, dobi, pasmine, statusa (`U skloništu`, `Udomljen`, `Na liječenju`) i veličine (`Mali`, `Srednji`, `Veliki`) uz osvježavanje tablice.
3. **Ažuriranje (`Ažuriraj`):** Odabir reda iz tablice, učitavanje podataka u polja, izmjena i snimanje u MongoDB prema ID-u.
4. **Brisanje (`Briši`):** Potvrda u dijalogu i brisanje odabranog kartona iz baze uz osvježavanje tablice.
5. **Udomljavanje (`Udomi psa`):** Potvrda udomljenja i promjena statusa u `Udomljen` bez brisanja zapisa iz baze.
6. **Export izvještaja (`Export`):** Generisanje čitljivog tekstualnog izvještaja sa zbirnim brojem pasa, raspodjelom po statusima i po veličinama.

## Pokretanje projekta
1. Pokrenuti lokalni **MongoDB** servis (`mongodb://localhost:27017`).
2. Otvoriti projekat u **IntelliJ IDEA** i provjeriti da je podešen **JDK 11** i dodan `mongodb-driver-sync` JAR/zavisnosti.
3. Pokrenuti klasu `pawpal.Main`.