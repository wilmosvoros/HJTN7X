package Service;

import Vehicle_P.EquipmentLevel;
import Vehicle_P.Vehicle;
import Exception.DuplicateLicensePlateException;
import Exception.VehicleNotFoundException;
import Persistence.VehicleRepository;
import Strategy.PricingStrategy;
import Strategy.StandardPricingStrategy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FleetService {
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final VehicleRepository repository;
    private PricingStrategy pricingStrategy;

    public FleetService(VehicleRepository repository) {
        this.repository = repository;
        this.pricingStrategy = new StandardPricingStrategy();
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        if (pricingStrategy == null) {
            throw new IllegalArgumentException("A díjszámítási stratégia nem lehet null.");
        }
        this.pricingStrategy = pricingStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public void addVehicle(Vehicle vehicle) throws DuplicateLicensePlateException {
        for (Vehicle existing : vehicles) {
            if (existing.getLicensePlate().equalsIgnoreCase(vehicle.getLicensePlate())) {
                throw new DuplicateLicensePlateException(vehicle.getLicensePlate());
            }
        }
        vehicles.add(vehicle);
    }

    public void removeVehicle(String licensePlate) throws VehicleNotFoundException {
        Vehicle target = findByLicensePlate(licensePlate);
        vehicles.remove(target);
    }

    public Vehicle findByLicensePlate(String licensePlate) throws VehicleNotFoundException {
        for (Vehicle v : vehicles) {
            if (v.getLicensePlate().equalsIgnoreCase(licensePlate.trim())) {
                return v;
            }
        }
        throw new VehicleNotFoundException(licensePlate);
    }

    public double calculateRentalCost(String licensePlate, int days) throws VehicleNotFoundException {
        if (days <= 0) {
            throw new IllegalArgumentException("A bérlési napok számának pozitívnak kell lennie.");
        }
        Vehicle vehicle = findByLicensePlate(licensePlate);
        return Vehicle.roundPrice(pricingStrategy.calculateTotal(vehicle, days));
    }

    // Alapértelmezett rendezés Comparable<Vehicle> alapján (rendszám szerint)
    public List<Vehicle> getSortedByLicensePlate() {
        List<Vehicle> copy = new ArrayList<>(vehicles);
        Collections.sort(copy);
        return copy;
    }

    // Rendezés lambdával (évjárat szerint csökkenő, legújabb elöl)
    public List<Vehicle> getSortedByYearDescending() {
        List<Vehicle> copy = new ArrayList<>(vehicles);
        copy.sort((v1, v2) -> Integer.compare(v2.getYear(), v1.getYear()));
        return copy;
    }

    // Rendezés Comparator + lambdával (effektív napi díj szerint növekvő)
    public List<Vehicle> getSortedByDailyRate() {
        List<Vehicle> copy = new ArrayList<>(vehicles);
        copy.sort(Comparator.comparingDouble(v -> v.calculateDailyRate()));
        return copy;
    }
    public List<Vehicle> searchVehicles(String query, String typeFilter, List<Vehicle> sourceList) {
        String q = (query == null) ? "" : query.trim().toLowerCase();
        String type = (typeFilter == null) ? "ALL" : typeFilter.trim().toUpperCase();

        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : sourceList) {
            boolean matchesType = switch (type) {
                case "CAR" -> v instanceof Vehicle_P.Car;
                case "BUS" -> v instanceof Vehicle_P.Bus;
                case "TRUCK" -> v instanceof Vehicle_P.Truck;
                default -> true;
            };

            boolean matchesQuery = q.isEmpty()
                    || v.getLicensePlate().toLowerCase().contains(q)
                    || v.getBrand().toLowerCase().contains(q)
                    || String.valueOf(v.getYear()).contains(q)
                    || v.getEquipmentLevel().getDisplayName().toLowerCase().contains(q);

            if (matchesType && matchesQuery) {
                result.add(v);
            }
        }
        return result;
    }

    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles);
    }

    public void saveFleet() throws IOException {
        repository.saveAll(vehicles);
    }

    public void loadFleet() throws IOException {
        vehicles.clear();
        vehicles.addAll(repository.loadAll());
    }
    public void updateVehicle(String licensePlate, double newBaseDailyRate, EquipmentLevel newEquipmentLevel)
            throws VehicleNotFoundException {
        Vehicle vehicle = findByLicensePlate(licensePlate);
        vehicle.setBaseDailyRate(newBaseDailyRate);
        vehicle.setEquipmentLevel(newEquipmentLevel);
    }

}
