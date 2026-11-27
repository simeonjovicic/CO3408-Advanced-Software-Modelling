import java.util.concurrent.Semaphore;

public class BinarySemaphore {
    static final Semaphore sem = new Semaphore(1);   // 1 permit

    public static void main(String[] args) {
        for (int i = 1; i <= 3; i++) {
            new Thread(BinarySemaphore::work, "Thread-" + i).start();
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
