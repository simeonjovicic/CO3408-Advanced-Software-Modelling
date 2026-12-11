package experiments;

import java.util.concurrent.*;

public class PoolDemoEightThreads {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(8); // Task 1 step 2: 8 workers instead of 3
        for (int i = 1; i <= 8; i++) {
            int taskId = i;
            pool.submit(() -> {
                String name = Thread.currentThread().getName();
                System.out.println("Task " + taskId + " run by " + name);
                sleep(200); // the task's work
            });
        }
        pool.shutdown(); // no new tasks
        pool.awaitTermination(10, TimeUnit.SECONDS); // wait for the rest
        System.out.println("All tasks finished");
    }

    static void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }
}
