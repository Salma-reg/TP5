/*
 * TP5 - Part 2, Step 3 : the same idea with Runnable instead of Thread
 *
 * RunnableTest implements the interface Runnable and is run by wrapping it in a
 * Thread:  new Thread(new RunnableTest()).start();
 *
 * Advantage: a Java class can extend only ONE class. If my class already
 * extends something else (for example a class from a GUI or a framework), I
 * cannot also extend Thread. Implementing Runnable leaves the single
 * inheritance slot free, so this approach is more flexible.
 *
 * Note: here run() is not a method of Thread, so to get the thread name I use
 * Thread.currentThread().getName() instead of getName().
 *
 * Run:
 *   java RunnableTest
 */
public class RunnableTest implements Runnable {

    private int counter = 0;

    @Override
    public void run() {
        while (true) {
            System.out.println(Thread.currentThread().getName() + ": " + counter++);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return; // stop the thread when it is interrupted
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Wrap each Runnable in a Thread and start it.
        Thread t0 = new Thread(new RunnableTest(), "Runnable-0");
        Thread t1 = new Thread(new RunnableTest(), "Runnable-1");
        Thread t2 = new Thread(new RunnableTest(), "Runnable-2");

        t0.start();
        t1.start();
        t2.start();

        Thread.sleep(500); // let them run together

        t0.interrupt();
        t1.interrupt();
        t2.interrupt();

        t0.join();
        t1.join();
        t2.join();

        System.out.println("All runnable threads terminated.");
    }
}
