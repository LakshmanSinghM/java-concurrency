// Practical Task – Concurrency – Synchronizers
// Thread synchronization using CyclicBarrier and ExecutorService

// In this task, we will use CyclicBarrier and ExecutorService to synchronize multiple threads 
// performing a complex task and then waiting until all threads complete execution in order to combine their results.

// Create a ComplexTask class representing a complex task that multiple threads will execute.
//  Each task should implement an execute() method that performs part of the complex task.

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

class ComplexTask {
    private int taskId;

    public ComplexTask(int taskId) {
        this.taskId = taskId;
    }

    public int execute() {
        // perform some tasks and return
        try {
            System.out.println("Task " + taskId + " executing on " + Thread.currentThread().getName());
            Thread.sleep((long) (Math.random() * 2000));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return taskId * 10;
    }
}

class ComplexTaskExecutor {
    private int poolSize;

    public ComplexTaskExecutor(int poolSize) {
        this.poolSize = poolSize;
    }

    public void executeTasks(int numberOfTasks) {
        List<Integer> results = Collections.synchronizedList(new ArrayList<>());

        CyclicBarrier cyclicBarrier = new CyclicBarrier(numberOfTasks, () -> {
            // sum the result of all the tasks

            int total = 0;
            for (int r : results) {
                total = total + r;
            }
            System.out.println("Combined results of the tasks " + total +" by Thread "+ Thread.currentThread().getName());
        });

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);

        for (int i = 1; i <= numberOfTasks; i++) {
            int taskId = i;

            pool.submit(() -> {
                try {

                    ComplexTask task = new ComplexTask(taskId);
                    int result = task.execute();

                    results.add(result);

                    System.out.println("Waiting at the barrier for others to reach " + Thread.currentThread().getName());
                    cyclicBarrier.await();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        pool.shutdown();
    }
}

public class ComplexTaskExecutorPractice {

    public static void main(String[] args) {
        ComplexTaskExecutor taskExecutor = new ComplexTaskExecutor(5); // Number of tasks to execute

        Runnable testRunnable = () -> {
            System.out.println(Thread.currentThread().getName() + " started the test.");

            // Execute tasks
            taskExecutor.executeTasks(5);

            System.out.println(Thread.currentThread().getName() + " completed the test.");
        };

        Thread thread1 = new Thread(testRunnable, "TestThread-1");
        Thread thread2 = new Thread(testRunnable, "TestThread-2");

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}