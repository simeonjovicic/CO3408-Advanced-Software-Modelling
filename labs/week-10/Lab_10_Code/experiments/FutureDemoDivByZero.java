package experiments;

import java.util.*;
import java.util.concurrent.*;

public class FutureDemoDivByZero {
    public static void main(String[] args)
            throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int n = i;
            results.add(pool.submit(() -> n == 3 ? 1 / 0 : n * n)); // Task 3 step 2: task 3 divides by zero
        }
        int sum = 0;
        for (Future<Integer> f : results) {
            sum += f.get(); // waits until it is ready
        }
        System.out.println("Sum of squares 1..5 = " + sum);
        pool.shutdown();
    }
}
