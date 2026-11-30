# Járműflotta Kezelő (FleetManager)

Java 17 alapú, objektumorientált járműflotta-nyilvántartó és bérleti díj kalkulátor alkalmazás, amely **konzolos** és **grafikus (Swing GUI)** felülettel is rendelkezik.

## Főbb funkciók
* **Járművek kezelése:** Személyautók (`Car`), buszok (`Bus`) és teherautók (`Truck`) felvétele, listázása, szerkesztése és törlése.
* **Keresés és szűrés:** Keresés rendszám, márka, évjárat vagy felszereltség alapján, típusszűréssel kombinálva.
* **Rendezés:** Rendszám, évjárat (legújabb elöl) és effektív napi díj szerint.
* **Polimorfikus díjszámítás:** Típus- és felszereltségfüggő napi díj, választható díjszabási stratégiákkal és kerekített végösszeggel.
* **Bérlési extrák:** Opcionális kiegészítők (GPS, gyerekülés, teljes körű biztosítás) dinamikus hozzáadása a bérleti díjhoz.
* **Perzisztencia:** Automatikus mentés és betöltés `fleet_data.csv` fájlba.

## Alkalmazott OOP elvek és tervezési minták
* **Öröklődés és polimorfizmus:** A `Vehicle` absztrakt ősosztályból származik a `Car`, `Bus` és `Truck`, eltérő `calculateDailyRate()` implementációval.
* **Strategy minta (`Strategy` csomag):** A bérleti díj számítása futásidőben cserélhető (`StandardPricingStrategy`, `LongTermPricingStrategy` – 7+ nap esetén 20% kedvezmény).
* **Decorator minta (`Decorator` csomag):** Az alap bérlés (`BaseRental`) futásidőben bővíthető extrákkal (`GpsDecorator`, `ChildSeatDecorator`, `FullInsuranceDecorator`).
* **Rétegzett architektúra & Repository minta:** Az adatkezelés (`Persistence`), az üzleti logika (`Service`) és a megjelenítés (`UI`) élesen elkülönül.
* **Saját kivételkezelés (`Exception` csomag):** `DuplicateLicensePlateException` és `VehicleNotFoundException`.

## Projektstruktúra
```text
HJTN7X/
├── docs/
│   ├── uml.md
│   └── user_stories.md
├── src/
│   └── main/
│       └── java/
│           ├── Decorator/        # Bérlési extrák (Decorator minta)
│           ├── Exception/        # Egyedi kivételek
│           ├── Persistence/      # CSV adattárolás (Repository)
│           ├── Service/          # Üzleti logika (FleetService)
│           ├── Strategy/         # Díjszámítási stratégiák (Strategy minta)
│           ├── UI/               # Konzolos menü (és Swing GUI, Ne vegye figyelembe a GUI-t)
│           ├── Vehicle_P/        # Domain modell (Vehicle, Car, Bus, Truck, EquipmentLevel)
│           └── Main.java         # Belépési pont
├── .gitignore
├── fleet_data.csv
├── LICENSE
├── pom.xml
└── README.md
