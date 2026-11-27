public class RaceDemoTimed {
    static int count = 0;

    static void increment() {
        count++;
    }

    static synchronized void incrementSync() {
        count++;
    }

    static void race(String label, Runnable task) throws InterruptedException {
        count = 0;
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        Thread t3 = new Thread(task);
        long start = System.currentTimeMillis();
        t1.start(); t2.start(); t3.start();
        t1.join();  t2.join();  t3.join();   // wait for all three to finish
        long end = System.currentTimeMillis();
        System.out.println(label + "  Expected: 300000  Actual: " + count
                + "  Time: " + (end - start) + " ms");
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable unsync = () -> {
            for (int i = 0; i < 100_000; i++) increment();
        };
        Runnable sync = () -> {
            for (int i = 0; i < 100_000; i++) incrementSync();
        };
        for (int run = 1; run <= 3; run++) {
            System.out.println("Run " + run);
            race("  unsynchronized", unsync);
            race("  synchronized  ", sync);
        }
    }
}
