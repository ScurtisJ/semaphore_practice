import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.LongAdder;

public class Server {

    private final Semaphore semaphore;
    private final LongAdder loginAttempts; // counts total login attempts. The longadder class does ]]]]]]
    private static final int NUM_USERS = 1000;

    public Server() {
        semaphore = new Semaphore(NUM_USERS);
        loginAttempts = new LongAdder();
        new Thread(this::printStatus).start(); // start printStatus thread
    }

    private void printStatus() {
        while (true) {
            try {
                Thread.sleep(1000);
                int currentUsers = NUM_USERS - semaphore.availablePermits();
                if (currentUsers == 0) {
                    break;
                }
                var result = "Current users: " + currentUsers +
                        ", login attempts: " + loginAttempts;
                System.out.println(result);
            } catch (InterruptedException e) {
                throw new RuntimeException();
            }
        }
        System.out.println("Server has serviced all requests! " +
                "The server handled " + loginAttempts.longValue() + " login attempts");
    }

    public boolean tryLogin() {
        loginAttempts.increment();
        return semaphore.tryAcquire();
    }

    public void logout() {
        semaphore.release();
    }
}