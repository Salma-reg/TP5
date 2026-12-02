/*
 * TP5 - Part 2, Step 2 : a first thread by extending Thread
 *
 * ThreadTest extends java.lang.Thread and overrides run(). Each thread just
 * prints its name and a counter every 100 ms, until it is interrupted.
 *
 * The main() method shows three things asked by the handout:
 *   a. the order in which the threads print (not always the same);
 *   b. the difference between start() and run();
 *   c. the state of a thread (getState()) at different moments.
 *
 * Run:
 *   java ThreadTest
 */
public class ThreadTest extends Thread {

    private int counter = 0;

    @Override
    public void run() {
        // Infinite loop: keep printing until someone interrupts this thread.
        while (true) {
            System.out.println(getName() + ": " + counter++);
            try {
                sleep(100); // 100 ms pause
            } catch (InterruptedException e) {
                // interrupt() was called -> leave run(), so the thread ends.
                return;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        // ----- Question c : states of a single thread -----
        System.out.println("=== Question c: thread states ===");
        ThreadTest t = new ThreadTest();
        t.setName("StateDemo");

        System.out.println("State before start() : " + t.getState());   // NEW
        t.start();
        System.out.println("State just after start() : " + t.getState()); // RUNNABLE

        Thread.sleep(300);   // let it print a few lines
        t.interrupt();       // ask it to stop
        t.join();            // wait until it has really finished
        System.out.println("State after interrupt() + join() : " + t.getState()); // TERMINATED

        // ----- Question a : order of several threads -----
        System.out.println();
        System.out.println("=== Question a: three threads running together ===");
        ThreadTest[] threads = new ThreadTest[3];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new ThreadTest();
            threads[i].setName("Thread-" + i);
        }
        // start() -> each run() executes in its OWN thread, in parallel.
        for (ThreadTest th : threads) {
            th.start();
        }

        Thread.sleep(500);   // watch them interleave for half a second

        // Stop all of them cleanly.
        for (ThreadTest th : threads) {
            th.interrupt();
        }
        for (ThreadTest th : threads) {
            th.join();
        }
        System.out.println("=== All threads terminated ===");
    }
}
