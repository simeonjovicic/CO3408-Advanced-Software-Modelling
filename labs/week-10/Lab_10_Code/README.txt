CO3408 – Lab 10: Thread Pools

Open this folder (Lab_10_Code) in IntelliJ and press the green Run arrow
next to main(), or run from this folder with JDK 17+:

    java PoolDemo.java          Task 1
    java PoolVsThreads.java     Task 2
    java FutureDemo.java        Task 3
    java PoolSizes.java         Task 4

Experiments (the modified versions the tasks ask for):

    java experiments/PoolDemoOneThread.java      Task 1 step 2: newFixedThreadPool(1)
    java experiments/PoolDemoEightThreads.java   Task 1 step 2: newFixedThreadPool(8)
    java experiments/FutureDemoDivByZero.java    Task 3 step 2: n == 3 ? 1 / 0 : n * n  (hangs -> stop with Ctrl+C / red Stop button)
    java experiments/PoolSizesMoreThreads.java   Task 4 extra: sizes 1,2,4,8,10,16, warm-up, 10x more CPU work

Tested with OpenJDK 25 on an Apple M4 (10 cores: 4 performance + 6 efficiency). Results:

PoolDemo run 1: Task 1,2,3,4,5,6,7,8 – threads 1,2,3,3,2,1,3,1
PoolDemo run 2: Task 3,2,1,6,5,4,7,8 – threads 3,2,1,1,2,3,1,2
  -> only 3 thread names, order differs between runs, always waves of 3.
PoolDemoOneThread:    all tasks on pool-1-thread-1, strictly 1..8, ~1.6 s.
PoolDemoEightThreads: thread-1..thread-8, one per task, random order, ~0.2 s.
PoolDemo (3 threads): ~0.6 s.

PoolVsThreads (new thread per task / pool of 4):
  run 1: 223 ms / 14 ms
  run 2: 228 ms / 11 ms
  run 3: 212 ms / 12 ms        -> pool about 18x faster

FutureDemo: Sum of squares 1..5 = 55
FutureDemoDivByZero:
  Exception in thread "main" java.util.concurrent.ExecutionException: java.lang.ArithmeticException: / by zero
      at java.base/java.util.concurrent.FutureTask.get(FutureTask.java:193)
      at experiments.FutureDemoDivByZero.main(FutureDemoDivByZero.java:17)     <- sum += f.get();
  Caused by: java.lang.ArithmeticException: / by zero
      at experiments.FutureDemoDivByZero.lambda$main$0(FutureDemoDivByZero.java:13)   <- the task
  Program does not end (pool.shutdown() never reached, worker threads keep the JVM alive).

PoolSizes (Cores: 10), I/O ms / CPU ms, 5 runs:
  Pool 1: 1674/205  1676/167  1665/186  1665/197  1668/183
  Pool 2:  829/129   840/90    835/115   836/117   829/115
  Pool 4:  421/82    416/46    421/74    419/73    419/65
  Pool 8:  210/35    210/41    211/54    210/52    208/48
  (run 4 is the one in Lab_10_Solved.docx; CPU numbers are noisy because one
   busyWork() only takes ~10 ms on the M4)

PoolSizesMoreThreads (10x CPU work, warm-up), I/O ms / CPU ms:
  Pool  1: 1674/1633   1670/1655
  Pool  2:  837/864     828/812
  Pool  4:  416/483     420/491
  Pool  8:  210/295     211/306
  Pool 10:  210/285     210/314
  Pool 16:  105/250     105/263
  -> I/O keeps halving, CPU flattens out at about the number of cores.
