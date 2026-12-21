package smartairport;

/**
 * In-memory coordinator using the custom data structures.
 */
public class AirportSystem {

    final TerminalGraph graph = new TerminalGraph();
    private final CustomLinkedList<Passenger> passengers = new CustomLinkedList<>();
    private final CustomLinkedList<Flight> flights = new CustomLinkedList<>();
    private final CustomLinkedList<BaggageItem> bags = new CustomLinkedList<>();
    private CustomQueue<BaggageItem> waiting = new CustomQueue<>();
    private FlightPriorityQueue schedule = new FlightPriorityQueue();
    private CustomStack<Runnable> history = new CustomStack<>();
    private int passengerSequence, bagSequence;

    public AirportSystem() {
        graph.addLocation("Baggage Hall");
        graph.addLocation("Gate A");
        graph.addLocation("Gate B");
        graph.addRoute("Baggage Hall", "Gate A", 5);
        graph.addRoute("Baggage Hall", "Gate B", 8);
    }

    private void clearHistory() {
        history = new CustomStack<>();
    }

    private Flight findFlight(String number) {
        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            if (f.number.equals(number)) {
                return f;
            }
        }
        return null;
    }

    private Flight flight(String number) {
        Flight f = findFlight(number);
        if (f == null) {
            throw new IllegalArgumentException("Flight not found");
        }
        return f;
    }

    private Passenger findPassenger(String id) {
        for (int i = 0; i < passengers.size(); i++) {
            Passenger p = passengers.get(i);
            if (p.id.equals(id)) {
                return p;
            }
        }
        return null;
    }

    private void rebuildSchedule() {
        schedule = new FlightPriorityQueue();
        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            if (f.status.equals("Waiting")) {
                schedule.enqueue(f);
            }
        }
    }

    public void addFlight(String number, String destination, int time, int priority, String gate) {
        if (findFlight(number) != null) {
            throw new IllegalArgumentException("Duplicate flight number");
        }
        if (!graph.contains(gate)) {
            throw new IllegalArgumentException("Add the gate as a location first");
        }
        Flight f = new Flight(number, destination, time, priority, gate);
        flights.addLast(f);
        schedule.enqueue(f);
        clearHistory();
    }

    public void checkIn(String id, String name, String number, int count) {
        Flight f = flight(number);
        if (!f.status.equals("Waiting")) {
            throw new IllegalArgumentException("Flight is not waiting");
        }
        if (findPassenger(id) != null) {
            throw new IllegalArgumentException("Duplicate passenger ID");
        }
        if (count < 0 || count > 100) {
            throw new IllegalArgumentException("Bag count must be 0 to 100");
        }
        Passenger p = new Passenger(id, name, number, count, ++passengerSequence);
        passengers.addLast(p);
        CustomLinkedList<BaggageItem> created = new CustomLinkedList<>();
        for (int i = 0; i < count; i++) {
            BaggageItem b = new BaggageItem("B" + (++bagSequence), id, number, f.gate);
            bags.addLast(b);
            waiting.enqueue(b);
            created.addLast(b);
        }
        history.push(() -> {
            passengers.remove(p);
            for (int i = 0; i < created.size(); i++) {
                BaggageItem b = created.get(i);
                waiting.remove(b);
                bags.remove(b);
            }
        });
    }

    public String boardNext() {
        if (schedule.isEmpty()) {
            throw new IllegalStateException("No waiting flights");
        }
        Flight f = schedule.peek();
        for (int i = 0; i < flights.size(); i++) {
            Flight other = flights.get(i);
            if (other.status.equals("Boarding") && other.gate.equals(f.gate)) {
                throw new IllegalStateException("Gate is occupied: " + f.gate);
            }
        }
        schedule.dequeue();
        f.status = "Boarding";
        clearHistory();
        return f.toString();
    }

    public String load(String number) {
        Flight f = flight(number);
        if (!f.status.equals("Boarding")) {
            throw new IllegalStateException("Flight must be boarding");
        }
        String path = graph.shortestPath("Baggage Hall", f.gate);
        if (path.startsWith("No route")) {
            throw new IllegalStateException(path);
        }
        int count = 0;
        for (int i = 0; i < waiting.size();) {
            BaggageItem b = waiting.get(i);
            if (b.flightNumber.equals(number)) {
                waiting.remove(b);
                b.status = "Loaded";
                f.loaded.push(b);
                count++;
            } else {
                i++;
            }
        }
        clearHistory();
        return "Route: " + path + " | loaded " + count + " bags in FIFO order";
    }

    public String unload(String number) {
        Flight f = flight(number);
        if (!f.status.equals("Boarding") || f.loaded.isEmpty()) {
            throw new IllegalStateException("No loaded bag to unload");
        }
        BaggageItem b = f.loaded.pop();
        b.status = "Waiting";
        waiting.enqueue(b);
        clearHistory();
        return "Unloaded " + b;
    }

    public String depart(String number) {
        Flight f = flight(number);
        if (!f.status.equals("Boarding")) {
            throw new IllegalStateException("Flight must be boarding");
        }
        for (int i = 0; i < waiting.size(); i++) {
            if (waiting.get(i).flightNumber.equals(number)) {
                throw new IllegalStateException("Load waiting bags first");
            }
        }
        CustomLinkedList<BaggageItem> popped = new CustomLinkedList<>();
        while (!f.loaded.isEmpty()) {
            BaggageItem b = f.loaded.pop();
            b.status = "Delivered";
            popped.addLast(b);
        }
        f.status = "Departed";
        history.push(() -> {
            f.status = "Boarding";
            for (int i = popped.size() - 1; i >= 0; i--) {
                BaggageItem b = popped.get(i);
                b.status = "Loaded";
                f.loaded.push(b);
            }
        });
        return "Departed " + number + "; delivered " + popped.size() + " bags in LIFO order";
    }

    public void cancel(String number) {
        Flight f = flight(number);
        if (!f.status.equals("Waiting") && !f.status.equals("Boarding")) {
            throw new IllegalStateException("Flight cannot be cancelled");
        }
        String old = f.status;
        CustomLinkedList<BaggageItem> snapshot = new CustomLinkedList<>(), queued = new CustomLinkedList<>(), loaded = new CustomLinkedList<>();
        for (int i = 0; i < waiting.size(); i++) {
            BaggageItem b = waiting.get(i);
            snapshot.addLast(b);
            if (b.flightNumber.equals(number)) {
                queued.addLast(b);
            }
        }
        for (int i = 0; i < queued.size(); i++) {
            BaggageItem b = queued.get(i);
            waiting.remove(b);
            b.status = "Cancelled";
        }
        while (!f.loaded.isEmpty()) {
            BaggageItem b = f.loaded.pop();
            b.status = "Cancelled";
            loaded.addLast(b);
        }
        schedule.remove(f);
        f.status = "Cancelled";
        history.push(() -> {
            f.status = old;
            for (int i = 0; i < queued.size(); i++) {
                queued.get(i).status = "Waiting";
            }
            waiting = new CustomQueue<>();
            for (int i = 0; i < snapshot.size(); i++) {
                waiting.enqueue(snapshot.get(i));
            }
            for (int i = loaded.size() - 1; i >= 0; i--) {
                BaggageItem b = loaded.get(i);
                b.status = "Loaded";
                f.loaded.push(b);
            }
            rebuildSchedule();
        });
    }

    public void removePassenger(String id) {
        Passenger p = findPassenger(id);
        if (p == null) {
            throw new IllegalArgumentException("Passenger not found");
        }
        Flight f = flight(p.flightNumber);
        if (f.status.equals("Departed")) {
            throw new IllegalStateException("Cannot remove a departed passenger");
        }
        for (int i = 0; i < bags.size();) {
            BaggageItem b = bags.get(i);
            if (b.ownerId.equals(id)) {
                waiting.remove(b);
                f.loaded.remove(b);
                bags.remove(b);
            } else {
                i++;
            }
        }
        passengers.remove(p);
        clearHistory();
    }

    public String undo() {
        if (history.isEmpty()) {
            return "Nothing to undo";
        }
        history.pop().run();
        return "Last tracked operation undone";
    }

    public String searchPassengers(String query) {
        StringBuilder out = new StringBuilder();
        String q = query.toLowerCase();
        for (int i = 0; i < passengers.size(); i++) {
            Passenger p = passengers.get(i);
            if (p.id.toLowerCase().contains(q) || p.name.toLowerCase().contains(q) || p.flightNumber.toLowerCase().contains(q)) {
                out.append(p).append(System.lineSeparator());
            }
        }
        return out.length() == 0 ? "No passengers" : out.toString();
    }

    public String searchFlights(String query) {
        StringBuilder out = new StringBuilder();
        String q = query.toLowerCase();
        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            if (f.number.toLowerCase().contains(q) || f.status.toLowerCase().contains(q)) {
                out.append(f).append(System.lineSeparator());
            }
        }
        return out.length() == 0 ? "No flights" : out.toString();
    }

    public String waitingBags() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < waiting.size(); i++) {
            out.append(waiting.get(i)).append(System.lineSeparator());
        }
        return out.length() == 0 ? "No waiting bags" : out.toString();
    }

    public String stats() {
        int boarding = 0, departed = 0, cancelled = 0, loaded = 0;
        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            if (f.status.equals("Boarding")) {
                boarding++;
            }
            if (f.status.equals("Departed")) {
                departed++;
            }
            if (f.status.equals("Cancelled")) {
                cancelled++;
            }
            loaded += f.loaded.size();
        }
        return "Passengers: " + passengers.size() + " | flights: " + flights.size() + " | waiting flights: " + schedule.size() + " | boarding: " + boarding + " | departed: " + departed + " | cancelled: " + cancelled + " | waiting bags: " + waiting.size() + " | loaded bags: " + loaded;
    }

}
