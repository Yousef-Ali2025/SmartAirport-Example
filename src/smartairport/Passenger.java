package smartairport;

/**
 * Passenger record; sequence records check-in order.
 */
public class Passenger {

    final String id, name, flightNumber;
    final int bagCount, sequence;

    public Passenger(String id, String name, String flightNumber, int bagCount, int sequence) {
        if (id.isBlank() || name.isBlank() || flightNumber.isBlank() || bagCount < 0) {
            throw new IllegalArgumentException("Invalid passenger");
        }
        this.id = id;
        this.name = name;
        this.flightNumber = flightNumber;
        this.bagCount = bagCount;
        this.sequence = sequence;
    }

    public String toString() {
        return id + " | " + name + " | flight " + flightNumber + " | bags " + bagCount + " | check-in #" + sequence;
    }
}
