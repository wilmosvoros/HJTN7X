package UI;

import Decorator.BaseRental;
import Decorator.ChildSeatDecorator;
import Decorator.FullInsuranceDecorator;
import Decorator.GpsDecorator;
import Decorator.RentalOption;
import Exception.DuplicateLicensePlateException;
import Exception.VehicleNotFoundException;
import Service.FleetService;
import Strategy.LongTermPricingStrategy;
import Strategy.StandardPricingStrategy;
import Vehicle_P.Bus;
import Vehicle_P.Car;
import Vehicle_P.EquipmentLevel;
import Vehicle_P.Truck;
import Vehicle_P.Vehicle;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final FleetService fleetService;
    private final Scanner scanner;

    public ConsoleMenu(FleetService fleetService) {
        this.fleetService = fleetService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        loadInitialData();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> listVehicles(fleetService.getSortedByLicensePlate(), "Flotta (rendszám szerint)");
                case "2" -> listVehicles(fleetService.getSortedByYearDescending(), "Flotta (évjárat szerint, legújabb elöl)");
                case "3" -> listVehicles(fleetService.getSortedByDailyRate(), "Flotta (effektív napi díj szerint)");
                case "4" -> searchVehiclesFlow();
                case "5" -> addVehicleFlow();
                case "6" -> editVehicleFlow();
                case "7" -> removeVehicleFlow();
                case "8" -> calculateRentalFlow();
                case "9" -> changePricingStrategyFlow();
                case "10" -> loadSampleData();
                case "11" -> saveData();
                case "0" -> {
                    saveData();
                    running = false;
                    System.out.println("Kilépés. Viszontlátásra!");
                }
                default -> System.out.println("Érvénytelen menüpont, próbáld újra.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== JÁRMŰFLOTTA KEZELŐ ===");
        System.out.println("Aktív díjszabás: " + fleetService.getPricingStrategy().getName());
        System.out.println("1.  Járművek listázása (rendszám szerint)");
        System.out.println("2.  Járművek listázása (évjárat szerint)");
        System.out.println("3.  Járművek listázása (napi díj szerint)");
        System.out.println("4.  Keresés és típusszűrés");
        System.out.println("5.  Új jármű felvétele");
        System.out.println("6.  Jármű szerkesztése");
        System.out.println("7.  Jármű törlése");
        System.out.println("8.  Bérleti díj kalkuláció & extrák");
        System.out.println("9.  Díjszámítási stratégia váltása");
        System.out.println("10. Mintaadatok betöltése");
        System.out.println("11. Mentés fájlba");
        System.out.println("0.  Mentés és kilépés");
        System.out.print("Választás: ");
    }

    private void listVehicles(List<Vehicle> vehicles, String title) {
        System.out.println("\n--- " + title + " (" + vehicles.size() + " db) ---");
        if (vehicles.isEmpty()) {
            System.out.println("Nincs megjeleníthető jármű.");
            return;
        }
        for (Vehicle v : vehicles) {
            System.out.println(v);
        }
    }

    private void searchVehiclesFlow() {
        System.out.print("Keresési kifejezés (rendszám, márka, év vagy felszereltség; üresen minden): ");
        String query = scanner.nextLine();

        System.out.println("Típusszűrés: 0 - Összes, 1 - Személyautó, 2 - Busz, 3 - Teherautó");
        System.out.print("Típus: ");
        String typeChoice = scanner.nextLine().trim();

        String typeCode = switch (typeChoice) {
            case "1" -> "CAR";
            case "2" -> "BUS";
            case "3" -> "TRUCK";
            default -> "ALL";
        };

        List<Vehicle> results = fleetService.searchVehicles(query, typeCode, fleetService.getSortedByLicensePlate());
        listVehicles(results, "Keresési találatok");
    }

    private void addVehicleFlow() {
        try {
            System.out.println("\nTípus kiválasztása: 1 - Személyautó (Car), 2 - Busz (Bus), 3 - Teherautó (Truck)");
            System.out.print("Típus: ");
            String type = scanner.nextLine().trim();

            System.out.print("Rendszám (pl. ABC-123): ");
            String plate = scanner.nextLine();

            System.out.print("Márka (pl. Toyota): ");
            String brand = scanner.nextLine();

            int year = readInt("Évjárat: ");
            double baseRate = readDouble("Alap napi díj (Ft): ");
            EquipmentLevel level = readEquipmentLevel();

            Vehicle vehicle;
            switch (type) {
                case "1" -> {
                    int capacity = readInt("Férőhelyek száma (1-9): ");
                    boolean automatic = readBoolean("Automata váltós? (i/n): ");
                    vehicle = new Car(plate, brand, year, baseRate, level, capacity, automatic);
                }
                case "2" -> {
                    int capacity = readInt("Férőhelyek száma (10-100): ");
                    boolean ac = readBoolean("Klímás? (i/n): ");
                    vehicle = new Bus(plate, brand, year, baseRate, level, capacity, ac);
                }
                case "3" -> {
                    double maxLoad = readDouble("Maximális terhelhetőség (kg): ");
                    vehicle = new Truck(plate, brand, year, baseRate, level, maxLoad);
                }
                default -> {
                    System.out.println("Ismeretlen járműtípus.");
                    return;
                }
            }

            fleetService.addVehicle(vehicle);
            System.out.println("Jármű sikeresen hozzáadva: " + vehicle.getLicensePlate());
        } catch (DuplicateLicensePlateException | IllegalArgumentException ex) {
            System.out.println("Hiba: " + ex.getMessage());
        }
    }

    private void editVehicleFlow() {
        System.out.print("Szerkesztendő jármű rendszáma: ");
        String plate = scanner.nextLine();
        try {
            Vehicle vehicle = fleetService.findByLicensePlate(plate);
            System.out.println("Jelenlegi adatok: " + vehicle);

            double newRate = readDouble("Új alap napi díj (Ft): ");
            EquipmentLevel newLevel = readEquipmentLevel();

            fleetService.updateVehicle(plate, newRate, newLevel);
            System.out.println("Jármű sikeresen frissítve: " + fleetService.findByLicensePlate(plate));
        } catch (VehicleNotFoundException | IllegalArgumentException ex) {
            System.out.println("Hiba: " + ex.getMessage());
        }
    }

    private void removeVehicleFlow() {
        System.out.print("Törlendő jármű rendszáma: ");
        String plate = scanner.nextLine();
        try {
            fleetService.removeVehicle(plate);
            System.out.println("Jármű sikeresen törölve.");
        } catch (VehicleNotFoundException ex) {
            System.out.println("Hiba: " + ex.getMessage());
        }
    }

    private void calculateRentalFlow() {
        System.out.print("Bérelni kívánt jármű rendszáma: ");
        String plate = scanner.nextLine();
        try {
            Vehicle vehicle = fleetService.findByLicensePlate(plate);
            int days = readInt("Bérlés időtartama (nap): ");

            RentalOption rental = new BaseRental(vehicle, days, fleetService.getPricingStrategy());

            if (readBoolean("Kérsz GPS navigációt (+2 000 Ft/nap)? (i/n): ")) {
                rental = new GpsDecorator(rental);
            }
            if (readBoolean("Kérsz gyerekülést (+1 500 Ft/nap)? (i/n): ")) {
                rental = new ChildSeatDecorator(rental);
            }
            if (readBoolean("Kérsz teljes körű biztosítást (+5 000 Ft/nap)? (i/n): ")) {
                rental = new FullInsuranceDecorator(rental);
            }

            double finalCost = Vehicle.roundPrice(rental.getCost());
            System.out.println("\n--- Bérleti díj összegzés ---");
            System.out.println(rental.getDescription());
            System.out.printf("Végösszeg: %,.0f Ft%n", finalCost);
        } catch (VehicleNotFoundException | IllegalArgumentException ex) {
            System.out.println("Hiba: " + ex.getMessage());
        }
    }

    private void changePricingStrategyFlow() {
        System.out.println("\nVálassz díjszabást:");
        System.out.println("1. Normál díjszabás");
        System.out.println("2. Hosszú távú bérlés (7+ nap esetén -20%)");
        System.out.print("Választás: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1" -> fleetService.setPricingStrategy(new StandardPricingStrategy());
            case "2" -> fleetService.setPricingStrategy(new LongTermPricingStrategy());
            default -> {
                System.out.println("Érvénytelen választás.");
                return;
            }
        }
        System.out.println("Aktív díjszabás frissítve: " + fleetService.getPricingStrategy().getName());
    }

    private void loadSampleData() {
        Vehicle[] samples = {
                new Car("ABC-123", "Toyota Corolla", 2022, 12000, EquipmentLevel.COMFORT, 5, true),
                new Bus("BUS-500", "Mercedes Tourismo", 2020, 45000, EquipmentLevel.PREMIUM, 50, true),
                new Truck("TRK-999", "Volvo FH", 2021, 30000, EquipmentLevel.BASIC, 12000)
        };
        int added = 0;
        for (Vehicle v : samples) {
            try {
                fleetService.addVehicle(v);
                added++;
            } catch (DuplicateLicensePlateException ignored) {
            }
        }
        System.out.println(added + " db minta jármű betöltve.");
    }

    private void loadInitialData() {
        try {
            fleetService.loadFleet();
            System.out.println("Betöltött járművek száma: " + fleetService.getAllVehicles().size());
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Figyelmeztetés: Nem sikerült az adatok betöltése (" + ex.getMessage() + ")");
        }
    }

    private void saveData() {
        try {
            fleetService.saveFleet();
            System.out.println("Adatok sikeresen elmentve.");
        } catch (IOException ex) {
            System.out.println("Hiba a mentés során: " + ex.getMessage());
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Kérlek, érvényes egész számot adj meg!");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException ex) {
                System.out.println("Kérlek, érvényes számot adj meg!");
            }
        }
    }

    private boolean readBoolean(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("i") || input.equals("igen") || input.equals("y")) {
                return true;
            }
            if (input.equals("n") || input.equals("nem")) {
                return false;
            }
            System.out.println("Kérlek, 'i' (igen) vagy 'n' (nem) választ adj meg!");
        }
    }

    private EquipmentLevel readEquipmentLevel() {
        while (true) {
            System.out.println("Felszereltség: 1 - Alap (BASIC), 2 - Komfort (COMFORT), 3 - Prémium (PREMIUM)");
            System.out.print("Választás: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> { return EquipmentLevel.BASIC; }
                case "2" -> { return EquipmentLevel.COMFORT; }
                case "3" -> { return EquipmentLevel.PREMIUM; }
                default -> System.out.println("Érvénytelen választás.");
            }
        }
    }
}