package smartairport;


import java.util.Scanner;

/**
 * Console interface for the in-memory SmartAirport example.
 */
public class Main {
    private static class InputEnded extends RuntimeException { }
    

    private static final Scanner INPUT = new Scanner(System.in);

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        if (!INPUT.hasNextLine()) {
            throw new InputEnded();
        }
        return INPUT.nextLine().trim();
    }

    private static int number(String prompt) {
        return Integer.parseInt(ask(prompt));
    }

    public static void main(String[] args) {
        AirportSystem airport = new AirportSystem();
        System.out.println("SmartAirport example - data is kept in memory only.");
        System.out.println("Default map: Baggage Hall, Gate A and Gate B.");
        System.out.println("Undo tracks check-in, cancellation and departure. Boarding, loading, unloading, adding flights and removing passengers clear history.");
        while (true) {
            try {
                System.out.println("\n1 Add flight  2 Check in  3 Search passengers  4 Search flights  5 Waiting bags");
                System.out.println("6 Board next  7 Route and load  8 Unload  9 Depart  10 Cancel flight");
                System.out.println("11 Remove passenger  12 Undo  13 Add location  14 Add route  15 Show map");
                System.out.println("16 Shortest path  17 Statistics  0 Exit");
                String choice = ask("Choice");
                switch (choice) {
                    case "1": {
                        String id = ask("Flight number");
                        String dest = ask("Destination");
                        int time = number("Departure order/time as integer");
                        int priority = number("Priority (1 urgent, 2 normal)");
                        String gate = ask("Gate location");
                        airport.addFlight(id, dest, time, priority, gate);
                        System.out.println("Flight added");
                        break;
                    }
                    case "2": {
                        String id = ask("Passenger ID");
                        String name = ask("Name");
                        String flight = ask("Flight number");
                        int count = number("Number of bags");
                        airport.checkIn(id, name, flight, count);
                        System.out.println("Checked in");
                        break;
                    }
                    case "3":
                        System.out.println(airport.searchPassengers(ask("ID, name or flight (blank for all)")));
                        break;
                    case "4":
                        System.out.println(airport.searchFlights(ask("Number or status (blank for all)")));
                        break;
                    case "5":
                        System.out.println(airport.waitingBags());
                        break;
                    case "6":
                        System.out.println(airport.boardNext());
                        break;
                    case "7":
                        System.out.println(airport.load(ask("Flight number")));
                        break;
                    case "8":
                        System.out.println(airport.unload(ask("Flight number")));
                        break;
                    case "9":
                        System.out.println(airport.depart(ask("Flight number")));
                        break;
                    case "10":
                        airport.cancel(ask("Flight number"));
                        System.out.println("Cancelled");
                        break;
                    case "11":
                        airport.removePassenger(ask("Passenger ID"));
                        System.out.println("Removed");
                        break;
                    case "12":
                        System.out.println(airport.undo());
                        break;
                    case "13":
                        airport.graph.addLocation(ask("Location name"));
                        System.out.println("Location added");
                        break;
                    case "14": {
                        String from = ask("First location");
                        String to = ask("Second location");
                        int minutes = number("Travel time in minutes");
                        airport.graph.addRoute(from, to, minutes);
                        System.out.println("Route added");
                        break;
                    }
                    case "15":
                        System.out.println(airport.graph.describe());
                        break;
                    case "16": {
                        String from = ask("Start");
                        String to = ask("Destination");
                        System.out.println(airport.graph.shortestPath(from, to));
                        break;
                    }
                    case "17":
                        System.out.println(airport.stats());
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Unknown choice");
                }
            } catch (InputEnded e) {
                return;
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
