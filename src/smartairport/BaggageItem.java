package smartairport;

/**
 * Tagged baggage linked to its owner and flight.
 */
public class BaggageItem {

    final String id, ownerId, flightNumber, gate;
    String status = "Waiting";

    public BaggageItem(String id, String ownerId, String flightNumber, String gate) {
        this.id = id;
        this.ownerId = ownerId;
        this.flightNumber = flightNumber;
        this.gate = gate;
    }

    public String toString() {
        return id + " | owner " + ownerId + " | flight " + flightNumber + " | gate " + gate + " | " + status;
    }
}
