
package fr.ensea.rts.tcp;

public class RunnableTest implements Runnable {

    private int counter = 0;

    @Override
    public void run() {
        while (true) {
            System.out.println(Thread.currentThread().getName() + ": " + counter++);

            try {
                Thread.sleep(100); // 100 ms
            } catch (InterruptedException e) {
                return; // stop the thread if interrupted
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        Thread t1 = new Thread(new RunnableTest());
        Thread t2 = new Thread(new RunnableTest());
        Thread t3 = new Thread(new RunnableTest());

        t1.start();
        t2.start();
        t3.start();

        // Let the threads execute for 500 ms
        Thread.sleep(500);

        // Stop the threads
        t1.interrupt();
        t2.interrupt();
        t3.interrupt();

        t1.join();
        t2.join();
        t3.join();
    }
}
