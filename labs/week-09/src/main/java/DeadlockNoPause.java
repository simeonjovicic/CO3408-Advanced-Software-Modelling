public class DeadlockNoPause {
    static final Object A = new Object();
    static final Object B = new Object();
    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (A) {
                System.out.println("t1 holds A, wants B");
                // pause();
                synchronized (B) { System.out.println("t1 has A and B"); }
            }
        }, "t1");
        Thread t2 = new Thread(() -> {
            synchronized (B) {               // opposite order!
                System.out.println("t2 holds B, wants A");
                // pause();
                synchronized (A) { System.out.println("t2 has A and B"); }
            }
        }, "t2");
        t1.start();
        t2.start();
    }
    static void pause() {                // makes the bad timing likely
        try { Thread.sleep(100); } catch (InterruptedException e) { }
    }
}
