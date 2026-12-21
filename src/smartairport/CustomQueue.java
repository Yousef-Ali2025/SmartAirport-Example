package smartairport;

public class CustomQueue<T> {

    private final CustomLinkedList<T> items = new CustomLinkedList<>();

    public void enqueue(T value) {
        items.addLast(value);
    }

    public T dequeue() {
        return items.removeFirst();
    }

    public T peek() {
        return items.peekFirst();
    }

    public boolean remove(T value) {
        return items.remove(value);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public T get(int index) {
        return items.get(index);
    }

}
