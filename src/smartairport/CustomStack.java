package smartairport;

public class CustomStack<T> {

    private final CustomLinkedList<T> items = new CustomLinkedList<>();

    public void push(T value) {
        items.addFirst(value);
    }

    public T pop() {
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
