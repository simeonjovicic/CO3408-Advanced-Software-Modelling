package experiments;

import java.util.concurrent.locks.ReentrantLock;

// Task 1, step 2: lock.lock() and lock.unlock() commented out
public class LockDemoNoLock {
    static int count = 0;
    static final ReentrantLock lock = new ReentrantLock();

    static void increment() {
        // lock.lock();              // acquire the lock
        try {
            count++;              // critical section
        } finally {
            // lock.unlock();        // ALWAYS release
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < 100_000; i++) increment();
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start(); t2.start();
        t1.join();  t2.join();    // wait for both threads to finish
        System.out.println("Expected: 200000   Actual: " + count);
    }
}
