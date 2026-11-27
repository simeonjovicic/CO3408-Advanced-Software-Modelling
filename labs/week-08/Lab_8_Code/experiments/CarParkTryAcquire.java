package experiments;

import java.util.concurrent.Semaphore;

// Task 4: spaces.acquire() replaced with tryAcquire()
public class CarParkTryAcquire {
    static final Semaphore spaces = new Semaphore(3);   // 3 parking spaces

    public static void main(String[] args) {
        for (int i = 1; i <= 6; i++) {
            new Thread(CarParkTryAcquire::park, "Car-" + i).start();
        }
    }

    static void park() {
        String car = Thread.currentThread().getName();
        try {
            if (!spaces.tryAcquire()) {          // no free space?
                System.out.println(car + " found no space and drove away.");
                return;                          // never parked: no release
            }
            try {
                int free = spaces.availablePermits();
                System.out.println(car + " parked. Free: " + free);
                Thread.sleep(1000);              // parked for 1 second
                System.out.println(car + " left.");
            } finally {
                spaces.release();                // the space is free again
            }
        } catch (InterruptedException e) {
            System.out.println(car + " was interrupted");
        }
    }
}
