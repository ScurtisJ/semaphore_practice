Here’s a **clear, detailed `README.md`** you can paste right into your repo — it explains the program, the Java concepts behind it, and the full process start to finish.

---

# Java Multithreading Semaphore Simulation

This project simulates a **server handling many login requests concurrently** using Java’s **ExecutorService** thread pool and a **Semaphore** to control access. It demonstrates how threads coordinate access to shared resources and how contention causes retry loops.

---

## 🧠 Key Concepts

### **Thread**

A thread is a single path of execution in a program. Multiple threads can run simultaneously (concurrently) to perform tasks in parallel.

### **Thread Pool (`ExecutorService`)**

A thread pool is a collection of reusable threads managed by Java’s `Executors` framework.
Instead of creating a new thread each time, you submit tasks to the pool, and it runs them on available worker threads.

### **ExecutorService**

An `ExecutorService` is an interface that manages thread pools. You submit tasks using:

* `execute(Runnable)` → runs a task, no return.
* `submit(Runnable or Callable)` → runs a task and gives back a `Future (future handle)` that lets you track, wait for, or cancel it.

### **Semaphore**

A semaphore is a concurrency control tool that limits how many threads can access a shared resource at once.
In this program:

```java
Semaphore semaphore = new Semaphore(100);
```

means **only 100 users can be “logged in” at a time**.

### **Thread.sleep(...)**

Pauses the current thread temporarily. While sleeping, that thread does no work but other threads continue running.

### **ThreadLocalRandom**

A fast **RNG (random number generator)** that gives each thread its own independent random source.
This avoids contention that would happen if many threads shared one `Random` object.

### **LongAdder**

A thread-safe counter optimized for high concurrency.
Instead of one variable shared by all threads, it uses internal “cells” so threads can increment independently, later summing them for a total.

---

## ⚙️ Workflow (Step-by-Step)

1. **Create the Server**

   ```java
   final Server server = new Server();
   ```

   * The server holds a semaphore (`100 permits`) and a `LongAdder` counter (`loginAttempts`).
   * It also starts a background thread that prints the current number of logged-in users and total attempts every second.

2. **Create a Thread Pool**

   ```java
   ExecutorService executor = Executors.newFixedThreadPool(NUM_REQUESTS);
   ```

   * This makes a pool with 1,000 available worker threads (based on `NUM_REQUESTS`).

3. **Submit Tasks (the for-loop)**

   ```java
   for (int i = 0; i < NUM_REQUESTS; i++) {
       executor.submit(() -> { ... });
   }
   ```

   * The **for-loop runs sequentially** on the main thread.
   * Each iteration **submits** a task to the thread pool.
   * The pool immediately begins running these tasks **concurrently** (at overlapping times) on worker threads.

4. **Each Task’s Behavior**
   Inside each submitted lambda:

   ```java
   while (!server.tryLogin()) {
       Thread.sleep(ThreadLocalRandom.current().nextInt(1000));
   }
   Thread.sleep(random.nextInt(1000));
   server.logout();
   ```

   * Each task repeatedly calls `tryLogin()`:

     * If the server still has a free permit (fewer than 100 users currently logged in), it succeeds and “logs in.”
     * If it fails (no permits left), it increments `loginAttempts` and sleeps for a random short time before retrying.
   * Once logged in, the task simulates being active (`Thread.sleep(random.nextInt(1000))`).
   * When done, it calls `logout()` to release the permit.

5. **Main Thread Cleanup**

   ```java
   executor.shutdown();
   executor.awaitTermination(60, TimeUnit.SECONDS);
   ```

   * After all tasks are submitted, the main thread tells the executor **no more new tasks** (`shutdown()`).
   * It then **waits** up to 60 seconds for all running tasks to finish (`awaitTermination`).

6. **Server Reporting**

   * While all this happens, the server’s `printStatus()` thread runs in the background.
   * Every second, it prints how many users are logged in and how many total login attempts have been made.
   * When everyone logs out (no users remain), it reports the final total attempts.

---

## 🧩 What the Output Means

* **“Current users: 100”** → Semaphore is full; 100 users are logged in.
* **“Login attempts: ####”** → Number of times any thread called `tryLogin()`, including failed tries.
* The final line:

  ```
  Server has serviced all requests! The server handled 5407 login attempts
  ```

  means all 1,000 simulated users eventually logged in and out, but due to contention, the server received 5,407 total login attempts before all succeeded.

---

## 💡 Summary

* The **Semaphore** limits access (max 100 concurrent logins).
* The **ExecutorService** manages thread creation and execution.
* **`submit()`** sends tasks to run *concurrently*, even though your `for` loop runs *sequentially*.
* **`ThreadLocalRandom`** ensures independent random waits per thread.
* **`LongAdder`** counts total login attempts efficiently across threads.
* The program demonstrates **real-world contention**, where limited capacity causes retries and exponential growth in total attempts.

---

Credit: https://www.youtube.com/watch?v=g19pjkJyGEU
