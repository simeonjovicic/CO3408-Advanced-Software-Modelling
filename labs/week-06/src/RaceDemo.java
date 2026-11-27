public class RaceDemo {
    static int count = 0;
 
    static void increment() {      // Task 3: add synchronized here
        count++;
    }
 
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < 100_000; i++) increment();
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start(); t2.start();
        t1.join();  t2.join();         // wait for both to finish
        System.out.println("Expected: 200000");
        System.out.println("Actual:   " + count);
    }
}
