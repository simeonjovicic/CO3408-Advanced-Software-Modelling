package experiments;

import java.util.concurrent.*;

public class PoolSizesMoreThreads {
    public static void main(String[] args) throws InterruptedException {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Cores: " + cores);
        busyWork(); busyWork(); // extra: warm-up, so JIT compiling is not timed in "Pool 1"
        // extra sizes: 10 = number of cores on my Mac, 16 = more threads than cores
        for (int size : new int[] {1, 2, 4, 8, 10, 16}) {
            long io = time(size, () -> sleep(100)); // waits, like I/O
            long cpu = time(size, PoolSizesMoreThreads::busyWork); // keeps a core busy
            System.out.printf("Pool %2d: I/O tasks %5d ms CPU tasks %5d ms%n",
                    size, io, cpu);
        }
    }

    static long time(int size, Runnable task) throws InterruptedException {
        long start = System.currentTimeMillis();
        ExecutorService pool = Executors.newFixedThreadPool(size);
        for (int i = 0; i < 16; i++) pool.submit(task); // 16 tasks
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        return System.currentTimeMillis() - start;
    }

    static void busyWork() {
        double x = 0;
        for (int i = 0; i < 200_000_000; i++) // extra: 10x more work, so times are not just noise
            x += Math.sqrt(i);
        if (x < 0) System.out.println(x); // stops the JIT skipping it
    }

    static void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }
}
