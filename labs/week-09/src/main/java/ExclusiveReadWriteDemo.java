import java.util.concurrent.locks.ReentrantReadWriteLock;
public class ExclusiveReadWriteDemo {
    static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    static int data = 0;
    static final long START = System.currentTimeMillis();
    public static void main(String[] args) {
        for (int i = 1; i <= 3; i++) {
            new Thread(ExclusiveReadWriteDemo::read, "Reader-" + i).start();
        }
        new Thread(ExclusiveReadWriteDemo::write, "Writer-1").start();
    }
    static void read() {
        lock.writeLock().lock();
        try {
            log("START, data = " + data);
            pause(500);                  // reading takes time
            log("end");
        } finally {
            lock.writeLock().unlock();
        }
    }
    static void write() {
        lock.writeLock().lock();
        try {
            log("START");
            data++;
            pause(500);
            log("end, data = " + data);
        } finally {
            lock.writeLock().unlock();
        }
    }
    static void log(String msg) {
        long t = System.currentTimeMillis() - START;
        String name = Thread.currentThread().getName();
        System.out.printf("%5d ms %s %s%n", t, name, msg);
    }
    static void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }
}
