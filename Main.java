import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) {
        Fork[] forks = new Fork[5];
        Philosopher[] philosophers = new Philosopher[5];

        for (int i=0; i<5; i++) {
            forks[i] = new Fork();
        }

        Table table = new Table(forks);

        Thread[] threads = new Thread[5];
        for (int i=0; i<5;i++) {
            Philosopher philosopher = new Philosopher(i,table);
            threads[i] = new Thread(philosopher, "Philosopher-"+i);
            threads[i].start();
        }
    }
}
