import java.util.concurrent.Semaphore;

public class Table {
    private final Fork[] forks;
    private final Semaphore waiter = new Semaphore(4, true);

    public Table (Fork[] forks) {
        this.forks = forks;
    }

    public void eat (int id, Runnable philosopherEatingAction) throws InterruptedException {
        waiter.acquire();
        forks[id].pickUp();
        forks[(id+1)%5].pickUp();

        try {
            philosopherEatingAction.run();
        } finally {
            forks[id].putDown();
            forks[(id+1)%5].putDown();
            waiter.release();
        }

    }
}
