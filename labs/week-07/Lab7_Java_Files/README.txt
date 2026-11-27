CO3408 – Lab 7: Thread States, Atomic Variables and Coordination

Run with JDK 17+ from this folder:

    java ThreadStates.java
    java AtomicDemo.java
    java ProducerConsumer.java
    java StopDemo.java

Experiments (versions required by the exercise):

    java experiments/ThreadStatesNoJoin.java
    java experiments/ProducerConsumerBroken.java

The broken producer/consumer example deliberately hangs after Item 1.
Stop it using Ctrl+C. Do not run it in a shared production environment.

Tested with OpenJDK 21. Results:

ThreadStates: NEW, RUNNABLE, TIMED_WAITING, TERMINATED
(Immediately after start(), RUNNABLE is not guaranteed; TIMED_WAITING is also possible.)
ThreadStatesNoJoin: line 4 normally TIMED_WAITING, not TERMINATED.
AtomicDemo: Actual 200000 on each of three runs.
ProducerConsumer: Produced and Consumed alternate from Item 1 to Item 5.
ProducerConsumerBroken: Produced Item 1, Consumed Item 1, then hangs.
StopDemo: working... printed a few times, followed by clean shutdown message.
