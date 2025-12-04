import java.util.*;

public class TransactionQueue {
    private Queue<Transaction> queue = new LinkedList<>();

    public void enqueue(Transaction t) {
        queue.offer(t);
    }

    public Transaction dequeue() {
        return queue.poll();
    }

    public Transaction peek() {
        return queue.peek();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public List<Transaction> listAll() {
        return new ArrayList<>(queue);
 }
}
