import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TestExample {

    // Question is like multi-step process once all steps done then submit the form and process each step/entity data parallely in the backend

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(4);

        //  the number of parties should be equal to number of task else this will keep waiting for long
        CyclicBarrier barrier = new CyclicBarrier(2, () -> {
            System.out.println("All tasks reached barrier");
        });

        for (int i = 1; i <= 2; i++) {
            int id = i;

            pool.submit(() -> {
                try {
                    System.out.println("Task " + id + " phase 1");
                    Thread.sleep(id * 1000);
                    barrier.await();
                    System.out.println("Task " + id + " phase 2");

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        pool.shutdown();
    }
}
