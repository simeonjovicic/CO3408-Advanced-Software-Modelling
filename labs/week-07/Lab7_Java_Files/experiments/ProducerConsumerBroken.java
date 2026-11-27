package experiments;

public class ProducerConsumerBroken {
    public static void main(String[] args) {
        Buffer buffer = new Buffer();
        Thread producer = new Thread(() -> {
            try { for (int i = 1; i <= 5; i++) buffer.put("Item " + i); }
            catch (InterruptedException e) { }
        });
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    buffer.take();
                    Thread.sleep(300);
                }
            }
            catch (InterruptedException e) { }
        });
        producer.start();
        consumer.start();
    }
}

class Buffer {
    private String item;
    private boolean full = false;

    public synchronized void put(String value) throws InterruptedException {
        while (full) wait();
        item = value;
        full = true;
        System.out.println("Produced " + value);
        notifyAll();
    }

    public synchronized String take() throws InterruptedException {
        while (!full) wait();
        full = false;
        System.out.println("   Consumed " + item);
        // notifyAll();
        return item;
    }
}
