CO3408 – Lab 8: Locks and Semaphores

Open this folder (Lab_8_Code) in IntelliJ and press the green Run arrow
next to main(), or run from this folder with JDK 17+:

    java LockDemo.java
    java BinarySemaphore.java
    java CarPark.java

Experiments (the modified versions the tasks ask for):

    java experiments/LockDemoNoLock.java      Task 1 step 2: lock()/unlock() commented out
    java experiments/BinarySemaphore2.java    Task 2 step 2: new Semaphore(2)
    java experiments/CarParkTryAcquire.java   Task 4: tryAcquire() instead of acquire()

Tested with OpenJDK 25. Results:

LockDemo: Actual 200000.
LockDemoNoLock (4 runs): 107364, 110425, 120901, 110215.
BinarySemaphore: ENTERED/leaving strictly alternate (one thread at a time).
BinarySemaphore2: two threads ENTERED before the first leaving; Thread-3 only after one left.
CarPark: at most 3 parked, Car-4/5/6 park only after a "left."; runs ~2 s.
CarParkTryAcquire: Car-4, 5, 6 "found no space and drove away."; runs ~1 s.
