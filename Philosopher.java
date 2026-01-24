public class Philosopher implements Runnable {
    private final int id;
    private final Table table;

    public Philosopher(int id, Table table) {
        this.id = id;
        this.table = table;
    }

    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            think();
            eat();
        }
    }

    public void think() {
        System.out.println("Philosohper " + id + " is thinking.");
        try {
            Thread.sleep((long) (Math.random() * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void eat() {
        try {
            table.eat(id, () -> {
               System.out.println("Philosopher " + id + " is eating.");
               try {
                   Thread.sleep((long) (Math.random() * 1000));
               }
               catch (InterruptedException e) {
                   Thread.currentThread().interrupt();
               }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
