import java.util.concurrent.*;

public class PoolSizes {
    public static void main(String[] args) throws InterruptedException {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Cores: " + cores);
        for (int size : new int[] {1, 2, 4, 8}) {
            long io = time(size, () -> sleep(100)); // waits, like I/O
            long cpu = time(size, PoolSizes::busyWork); // keeps a core busy
            System.out.printf("Pool %d: I/O tasks %5d ms CPU tasks %5d ms%n",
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
        for (int i = 0; i < 20_000_000; i++) x += Math.sqrt(i);
        if (x < 0) System.out.println(x); // stops the JIT skipping it
    }

    static void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }
}
