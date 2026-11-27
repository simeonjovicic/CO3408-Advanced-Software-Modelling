public class StopDemo {
    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            while (running) {
                System.out.println("working...");
                try { Thread.sleep(300); }
                catch (InterruptedException e) { break; }
            }
            System.out.println("worker tidied up and stopped");
        });
        worker.start();
        Thread.sleep(1000);
        running = false;
        worker.interrupt();
        worker.join();
    }
}
