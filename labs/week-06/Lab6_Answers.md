# Lab 6 – Exploring Concurrency in Java – Answers

Programs: `src/` (run with `java <ClassName>.java`, JDK 25)

| File | Task |
|---|---|
| `HelloThreads.java` | Task 1, original version with `start()` |
| `HelloThreadsRun.java` | Task 1, step 2, `start()` changed to `run()` |
| `RaceDemo.java` | Task 2, unsynchronized counter |
| `RaceDemoSync.java` | Task 3, `static synchronized void increment()` |
| `RaceDemoTimed.java` | Finished early: three threads, both versions timed |

---

## Task 1 – Two threads at once

Output of the two runs with `start()`:

```
Run 1                              Run 2
main finished starting threads     Thread-A count 1
Thread-B count 1                   main finished starting threads
Thread-A count 1                   Thread-B count 1
Thread-B count 2                   Thread-A count 2
Thread-A count 2                   Thread-B count 2
Thread-B count 3                   Thread-A count 3
Thread-A count 3                   Thread-B count 3
Thread-B count 4                   Thread-A count 4
Thread-A count 4                   Thread-B count 4
Thread-B count 5                   Thread-A count 5
Thread-A count 5                   Thread-B count 5
```

Output with `run()`:

```
main count 1
main count 2
main count 3
main count 4
main count 5
main count 1
main count 2
main count 3
main count 4
main count 5
main finished starting threads
```

**Q1. Is the order of "Thread-A" and "Thread-B" lines the same in both runs? Why?**

No. In run 1 Thread-B printed first in every pair, in run 2 Thread-A did. `start()` only makes a
thread ready to run; the thread scheduler of the operating system/JVM decides which thread
actually gets a CPU core and when. Both threads sleep for the same 200 ms and wake up at almost
the same moment, so which of the two prints next depends on timing details we do not control
(other processes, CPU load, how fast each thread was created). The order is non-deterministic and
can be different on every run.

**Q2. Why is "main finished starting threads" printed first?**

`start()` does not wait for the new thread. It creates the thread and returns immediately, so the
main thread goes straight on to its `println`. The new threads first have to be set up and
scheduled before they can print, which usually takes longer than main's single `println`. It is
not guaranteed though, it is a race as well: in my run 2 "Thread-A count 1" came before the main
message. The program keeps running after main has finished because Thread-A and Thread-B are
normal (non-daemon) threads, and the JVM only exits when all of them are done.

**Q3. With `run()` instead of `start()`, what changed? Which thread did the counting?**

`run()` is just an ordinary method call, so no new thread is started. The main thread did all the
counting itself, which is why every line says "main count" instead of "Thread-A"/"Thread-B".
Everything runs one after the other: first the five counts of `a.run()`, then the five counts of
`b.run()`, and only then "main finished starting threads", which is now printed last. There is no
interleaving any more, the output is the same on every run and the program takes about 2 seconds
(10 × 200 ms) instead of about 1 second.

---

## Task 2 – Create a race condition

|  | Run 1 | Run 2 | Run 3 |
|---|---|---|---|
| Actual value | 105746 | 197325 | 168634 |

(Expected: 200000)

**Q1. Why is the value usually less than 200,000?**

`count++` is not one operation but three: read `count` from memory, add 1, write the result back.
The two threads run at the same time, so these steps can interleave. Example: `count` is 500,
Thread 1 reads 500, Thread 2 also reads 500, both add 1, both write 501. Two increments happened
but the counter only went up by one; one update was lost. This happens many times during the
100,000 iterations, so the result ends up too low, and by a different amount each run because it
depends on how the threads happened to be scheduled. Only if the threads barely overlap (for
example one finishes before the other really starts) can the result be exactly right.

**Q2. What does `join()` do here? What could happen without it?**

`t1.join()` makes the main thread wait until `t1` has finished, `t2.join()` the same for `t2`. So
`count` is only printed once both threads have done all their increments. Without `join()` main
would print straight after starting the threads, while they are still counting (or have not even
started), so it would print 0 or some random partial value. `join()` also guarantees that main
sees the final value the threads wrote.

---

## Task 3 – Fix it with `synchronized`

|  | Run 1 | Run 2 | Run 3 |
|---|---|---|---|
| Actual value | 200000 | 200000 | 200000 |

**Q1. What value do you get now? Is it the same every time?**

Exactly 200,000, and it is the same in every run.

**Q2. In your own words, what does `synchronized` guarantee?**

Only one thread at a time can be inside `increment()`. Before entering, a thread has to take the
lock (here the lock belongs to the `RaceDemoSync` class, because the method is `static`); any other
thread that wants in has to wait until the lock is released. So read, add 1 and write happen as one
indivisible step and no update can get lost. It also guarantees visibility: whatever a thread
wrote before releasing the lock is seen by the next thread that takes it.

**Q3. Name one real system where a lost update like this would be a serious bug.**

A banking system. If two transactions update the same account balance at the same time (for
example a card payment and a transfer), both read the old balance, each subtracts its own amount
and writes back, and one of the two transactions simply disappears. The bank either loses money
or the customer's balance is wrong. The same problem appears in seat/ticket booking (one seat sold
twice) and in online shop stock counts (selling more items than are in stock).

---

## Finished early? – Three threads and timing

`RaceDemoTimed.java` uses three threads (expected value 300,000) and measures
`System.currentTimeMillis()` before `start()` and after `join()`, for both versions:

```
Run 1
  unsynchronized  Expected: 300000  Actual: 110744  Time: 4 ms
  synchronized    Expected: 300000  Actual: 300000  Time: 52 ms
Run 2
  unsynchronized  Expected: 300000  Actual: 111404  Time: 2 ms
  synchronized    Expected: 300000  Actual: 300000  Time: 53 ms
Run 3
  unsynchronized  Expected: 300000  Actual: 210753  Time: 2 ms
  synchronized    Expected: 300000  Actual: 300000  Time: 53 ms
```

**Which is slower, and why?**

The synchronized version is much slower, about 50 ms compared with 2–4 ms (roughly 15–25 times).
Every one of the 300,000 calls has to acquire and release the lock. Because three threads want the
same lock all the time, they keep blocking each other: a thread that does not get the lock has to
wait and be woken up again, and the CPU cores have to hand the lock and the latest value of
`count` back and forth between them. In effect the threads take turns instead of running in
parallel. The unsynchronized version runs completely in parallel without any coordination, so it
is fast, but its result is wrong, which makes the speed worthless. Correctness costs time, so
locks should protect only the code that really needs it (alternatives such as `AtomicInteger`, or
giving each thread its own local counter and adding them up at the end, are faster and still
correct).
