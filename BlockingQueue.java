
// Practical Task – Concurrency – Blocking Queue
// Assume you have a thread pool and you want to implement a blocking queue for transferring tasks between threads.
//  Create a BlockingQueue class that provides safe addition and retrieval of elements between
//  producers and consumers in the context of a thread pool.

// The BlockingQueue class should contain the methods enqueue() for adding an element to the queue and dequeue() for retrieving an element. 
// If the queue is empty, dequeue() must block the calling thread until a new element appears.

// The queue must have a fixed size.

// Use the wait() and notify() mechanisms to coordinate between producers and consumers. 
// Implement a size() method that returns the current size of the queue.

import java.util.*;

public class BlockingQueue<T> {

    private Queue<T> queue = new LinkedList<>();
    private int capacity;

    public BlockingQueue(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void enqueue(T item) throws InterruptedException {

        while (queue.size() == capacity) {
            wait(); // queue full
            System.out.println("Queue is full waiting to be consumed ");
            Thread.sleep(2000); // to see output in understanable way
        }

        queue.add(item);

        System.out.println("Adde the element " + item);

        // notifyAll(); // wake consumers

         notify();  // wake one of the consumer which in our current case

    }

    public synchronized int getSize() {
        return queue.size();
    }

    public synchronized T dequeue() throws InterruptedException {

        while (queue.isEmpty()) {
            wait(); // queue empty , wait and let the producer produce the tasks
            System.out.println("Queue is empty so waiting for the producer to produce");
            Thread.sleep(2000); // to see output in understanable way
        }

        T item = queue.remove();

        // notifyAll(); // wake producers
         notify();  // wake one of the producer which in our current case

        return item;
    }

    public static void main(String[] args) {

        BlockingQueue<Integer> q = new BlockingQueue<>(3);

        Thread producer = new Thread(() -> {
            try {
                while (true) {
                    for (int i = 0; i < 10; i++) {
                        q.enqueue(i);
                    }
                }
            } catch (Exception e) {
            }
        });

        Thread consmer = new Thread(() -> {
            try {
                while (true) {
                    for (int i = 0; i < 10; i++) {
                        System.out.println("Consuming = "+q.dequeue());
                    }
                }
            } catch (Exception e) {
            }
        });

        producer.start(); // we can create multiple consumer and producer
        consmer.start();
    }
}