import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int NUM_REQUESTS = 1000;

    public static void main(String[] args) throws InterruptedException {
        final Server server = new Server();
        final Random random = new Random();

        ExecutorService executor = Executors.newFixedThreadPool(NUM_REQUESTS);
        try {
            for (int i = 0; i < NUM_REQUESTS; i++) {
                executor.submit(() -> {
                    boolean loggedIn = false;
                    try {

                        // Keep trying to "log in" until it works
                        while (!server.tryLogin()) {
                            Thread.sleep(ThreadLocalRandom.current().nextInt(1000)); //
                        }
                        loggedIn = true;

                        // Simulate some work while logged in
                        Thread.sleep(random.nextInt(1000));

                    } catch (InterruptedException e) {
                        // Preserve interrupt status; task will end
                        Thread.currentThread().interrupt();
                    } finally {
                        // Only release if we actually acquired
                        if (loggedIn) {
                            server.logout();
                        }
                    }
                });
            }
        } finally {
            executor.shutdown();   // stop accepting new tasks
            executor.awaitTermination(60, TimeUnit.SECONDS); // wait for completion
        }
    }
}
