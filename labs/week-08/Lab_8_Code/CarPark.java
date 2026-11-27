import java.util.concurrent.Semaphore;

public class CarPark {
    static final Semaphore spaces = new Semaphore(3);   // 3 parking spaces

    public static void main(String[] args) {
        for (int i = 1; i <= 6; i++) {
            new Thread(CarPark::park, "Car-" + i).start();
        }
    }

    static void park() {
        String car = Thread.currentThread().getName();
        try {
            spaces.acquire();                    // wait for a free space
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
