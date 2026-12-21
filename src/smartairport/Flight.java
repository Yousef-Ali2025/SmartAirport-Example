package smartairport;

/**
 * Flight times are integer ordering values in this example.
 */
public class Flight {

    final String number, destination, gate;
    final int departure, priority;
    String status = "Waiting";
    final CustomStack<BaggageItem> loaded = new CustomStack<>();

    public Flight(String number, String destination, int departure, int priority, String gate) {
        if (number.isBlank() || destination.isBlank() || gate.isBlank() || departure < 0 || (priority != 1 && priority != 2)) {
            throw new IllegalArgumentException("Invalid flight");
        }
        this.number = number;
        this.destination = destination;
        this.departure = departure;
        this.priority = priority;
        this.gate = gate;
    }

    public String toString() {
        return number + " to " + destination + " | time " + departure + " | priority " + priority + " | gate " + gate + " | " + status;
    }
}
