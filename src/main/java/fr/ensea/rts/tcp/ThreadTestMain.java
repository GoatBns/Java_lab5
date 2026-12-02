
package fr.ensea.rts.tcp;

public class ThreadTestMain {

    public static void main(String[] args) throws InterruptedException {

        // Create three threads
        ThreadTest t1 = new ThreadTest();
        ThreadTest t2 = new ThreadTest();
        ThreadTest t3 = new ThreadTest();

        // State before start()
        System.out.println("Before start: " + t1.getState());

        // Start the threads
        t1.start();
        t2.start();
        t3.start();

        // State just after start()
        System.out.println("Just after start: " + t1.getState());

        // Let the threads execute for a while
        Thread.sleep(500);

        // Interrupt the first thread
        t1.interrupt();

        // Wait for the first thread to finish
        t1.join();

        // State after interrupt() and join()
        System.out.println("After interrupt and join: " + t1.getState());

        // Stop the other threads
        t2.interrupt();
        t3.interrupt();

        t2.join();
        t3.join();
    }
}
