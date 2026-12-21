package smartairport;

public class FlightPriorityQueue {

    private final CustomLinkedList<Flight> items = new CustomLinkedList<>();

    private int compare(Flight a, Flight b) {
        int p = Integer.compare(a.priority, b.priority);
        return p != 0 ? p : Integer.compare(a.departure, b.departure);
    }

    public void enqueue(Flight flight) {
        int i = 0;
        while (i < items.size() && compare(items.get(i), flight) <= 0) {
            i++;
        }
        items.add(i, flight);
    }

    public Flight dequeue() {
        return items.removeFirst();
    }

    public Flight peek() {
        return items.peekFirst();
    }

    public boolean remove(Flight flight) {
        return items.remove(flight);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public Flight get(int index) {
        return items.get(index);
    }

}
