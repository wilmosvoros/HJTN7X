package Persistence;

import Vehicle_P.Vehicle;
import java.io.IOException;
import java.util.List;

public interface VehicleRepository {
    void saveAll(List<Vehicle> vehicles) throws IOException;
    List<Vehicle> loadAll() throws IOException;
}
