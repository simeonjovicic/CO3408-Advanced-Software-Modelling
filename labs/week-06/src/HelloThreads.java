public class HelloThreads {
    public static void main(String[] args) {
        Runnable task = () -> {
            String name = Thread.currentThread().getName();
            for (int i = 1; i <= 5; i++) {
                System.out.println(name + " count " + i);
                try { Thread.sleep(200); }
                catch (InterruptedException e) { return; }
            }
        };
        Thread a = new Thread(task, "Thread-A");
        Thread b = new Thread(task, "Thread-B");
        a.start();   // try changing to a.run() later
        b.start();
        System.out.println("main finished starting threads");
    }
}
