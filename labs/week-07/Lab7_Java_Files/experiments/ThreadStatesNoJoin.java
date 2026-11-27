package experiments;

public class ThreadStatesNoJoin {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try { Thread.sleep(500); } catch (InterruptedException e) { }
        }, "worker");

        System.out.println("1. After new:       " + worker.getState());
        worker.start();
        System.out.println("2. After start():  " + worker.getState());
        Thread.sleep(100);
        System.out.println("3. While sleeping: " + worker.getState());
        // worker.join();
        System.out.println("4. After join():   " + worker.getState());
    }
}
