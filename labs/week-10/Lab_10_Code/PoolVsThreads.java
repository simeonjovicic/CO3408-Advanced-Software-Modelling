import java.util.concurrent.*;

public class PoolVsThreads {
    static final int TASKS = 10_000;

    public static void main(String[] args) throws InterruptedException {
        Runnable tiny = () -> Math.sqrt(42); // a very small task

        long start = System.currentTimeMillis();
        Thread[] threads = new Thread[TASKS];
        for (int i = 0; i < TASKS; i++) { // one new thread per task
            threads[i] = new Thread(tiny);
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        long perTask = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        for (int i = 0; i < TASKS; i++) pool.submit(tiny); // reuse 4 threads
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        long pooled = System.currentTimeMillis() - start;

        System.out.println("New thread per task: " + perTask + " ms");
        System.out.println("Thread pool (4): " + pooled + " ms");
    }
}
