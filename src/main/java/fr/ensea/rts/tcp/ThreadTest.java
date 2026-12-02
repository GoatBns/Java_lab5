
package fr.ensea.rts.tcp;

public class ThreadTest extends Thread {

    private int counter = 0;

    @Override
    public void run() {
        while (true) {
            System.out.println(getName() + ": " + counter++);

            try {
                sleep(100); // 100 ms
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
