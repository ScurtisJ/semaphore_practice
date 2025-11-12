import java.util.concurrent.Semaphore;

public class semaphoreExample {
    public static void main(String[] args) throws InterruptedException {
        Semaphore semaphore;
        semaphore = new Semaphore(1); // This semaphore allows 1 permit meaning only 1 thread can access the resource at a time.

        semaphore.acquire(); //Can block the thread if no permits are available, meaning it will wait until a permit is released.
        semaphore.release();

        System.out.println(semaphore.availablePermits()); //Prints the number of available permits, which is 1 in this case.
        

    }
    
}
