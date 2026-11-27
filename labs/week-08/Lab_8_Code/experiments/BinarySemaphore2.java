package experiments;

import java.util.concurrent.Semaphore;

// Task 2, step 2: new Semaphore(1) changed to new Semaphore(2)
public class BinarySemaphore2 {
    static final Semaphore sem = new Semaphore(2);   // 2 permits

    public static void main(String[] args) {
        for (int i = 1; i <= 3; i++) {
            new Thread(BinarySemaphore2::work, "Thread-" + i).start();
        }
    }

    static void work() {
        String name = Thread.currentThread().getName();
        try {
            sem.acquire();               // take the permit (or wait)
            try {
                System.out.println(name + " ENTERED");
                Thread.sleep(500);       // the critical section
                System.out.println(name + " leaving");
            } finally {
                sem.release();           // give it back
            }
        } catch (InterruptedException e) {
            System.out.println(name + " was interrupted");
        }
    }
}
