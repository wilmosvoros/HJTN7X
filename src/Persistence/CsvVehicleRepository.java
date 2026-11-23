package Persistence;

import Vehicle_P.Bus;
import Vehicle_P.Car;
import Vehicle_P.EquipmentLevel;
import Vehicle_P.Truck;
import Vehicle_P.Vehicle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CsvVehicleRepository implements VehicleRepository {
    private final String filePath;

    public CsvVehicleRepository(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void saveAll(List<Vehicle> vehicles) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Vehicle v : vehicles) {
                writer.write(toCsvRow(v));
                writer.newLine();
            }
        }
    }

    @Override
    public List<Vehicle> loadAll() throws IOException {
        List<Vehicle> vehicles = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return vehicles;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                vehicles.add(fromCsvRow(line));
            }
        }
        return vehicles;
    }

    private String toCsvRow(Vehicle v) {
        String common = String.join(";",
                v.getLicensePlate(),
                v.getBrand(),
                String.valueOf(v.getYear()),
                String.valueOf(v.getBaseDailyRate()),
                v.getEquipmentLevel().name());

        if (v instanceof Car car) {
            return String.join(";", "CAR", common,
                    String.valueOf(car.getPassengerCapacity()),
                    String.valueOf(car.isAutomatic()));
        } else if (v instanceof Bus bus) {
            return String.join(";", "BUS", common,
                    String.valueOf(bus.getPassengerCapacity()),
                    String.valueOf(bus.hasAirConditioning()));
        } else if (v instanceof Truck truck) {
            return String.join(";", "TRUCK", common,
                    String.valueOf(truck.getMaxLoadKg()));
        }
        throw new IllegalArgumentException("Ismeretlen járműtípus: " + v.getClass().getSimpleName());
    }

    private Vehicle fromCsvRow(String line) {
        String[] parts = line.split(";");
        String type = parts[0];
        String plate = parts[1];
        String brand = parts[2];
        int year = Integer.parseInt(parts[3]);
        double baseRate = Double.parseDouble(parts[4]);
        EquipmentLevel level = EquipmentLevel.valueOf(parts[5]);

        return switch (type) {
            case "CAR" -> new Car(plate, brand, year, baseRate, level,
                    Integer.parseInt(parts[6]), Boolean.parseBoolean(parts[7]));
            case "BUS" -> new Bus(plate, brand, year, baseRate, level,
                    Integer.parseInt(parts[6]), Boolean.parseBoolean(parts[7]));
            case "TRUCK" -> new Truck(plate, brand, year, baseRate, level,
                    Double.parseDouble(parts[6]));
            default -> throw new IllegalArgumentException("Érvénytelen típus a CSV fájlban: " + type);
        };
    }
}