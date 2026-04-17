import java.util.LinkedList;

// Unit 5: Collections & Generics
// Generic class MessageQueue<T> using LinkedList<T>
public class MessageQueue<T> {
    private LinkedList<T> queue = new LinkedList<>();

    public synchronized void enqueue(T message) {
        queue.addLast(message);
    }

    public synchronized T dequeue() {
        if (queue.isEmpty()) {
            return null;
        }
        return queue.removeFirst();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
}
