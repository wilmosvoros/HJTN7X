import Persistence.CsvVehicleRepository;
import Persistence.VehicleRepository;
import Service.FleetService;
import UI.ConsoleMenu;
import UI.FleetGui;

import javax.swing.SwingUtilities;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        VehicleRepository repository = new CsvVehicleRepository("fleet_data.csv");
        FleetService fleetService = new FleetService(repository);

        System.out.println("Válassz indítási módot:");
        System.out.println("1. Konzolos felület");
        System.out.println("2. Grafikus felület (Swing GUI)");
        System.out.print("Választás: ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        if (choice.equals("2")) {
            SwingUtilities.invokeLater(() -> {
                FleetGui gui = new FleetGui(fleetService);
                gui.setVisible(true);
            });
        } else {
            ConsoleMenu menu = new ConsoleMenu(fleetService);
            menu.start();
        }
    }
}