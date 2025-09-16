import java.util.Random;
import java.util.concurrent.Semaphore;

public class ServerSimulation {
    static final int THREAD_COUNT = 21;
    static final Semaphore dbSemaphore = new Semaphore(1);
    static final Random rand = new Random();

    public static void main(String[] args) {
        System.out.println("=== Server Simulation (21 threads) ===");
        for (int i = 1; i <= THREAD_COUNT; i++) {
            new Worker(i).start();
        }
    }

    static class Worker extends Thread {
        int id;
        public Worker(int id) { this.id = id; setName("Worker-" + id); }

        public void run() {
            try {
                int mod = id % 3;
                if (mod == 1) {
                    doCalc(200, 1000, "calc1");
                    doDB(1000, "trans1");
                    doCalc(200, 1000, "calc2");
                    doDB(1000, "trans2");
                } else if (mod == 2) {
                    doCalc(500, 1500, "calc1");
                    doDB(1500, "trans1");
                    doCalc(500, 1500, "calc2");
                    doDB(1500, "trans2");
                    doCalc(500, 1500, "calc3");
                    doDB(1500, "trans3");
                } else {
                    doCalc(1000, 2000, "calc1");
                    doDB(1500, "trans1");
                    doCalc(1000, 2000, "calc2");
                    doDB(1500, "trans2");
                    doCalc(1000, 2000, "calc3");
                    doDB(1500, "trans3");
                }
                log("finished all steps");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        void doCalc(int minMs, int maxMs, String step) throws InterruptedException {
            int dur = minMs + rand.nextInt(maxMs - minMs + 1);
            log("START " + step + " for " + dur + "ms");
            Thread.sleep(dur);
            log("END   " + step);
        }

        void doDB(int ms, String step) throws InterruptedException {
            log("WANTS DB " + step + " - waiting for DB semaphore");
            dbSemaphore.acquire();
            try {
                log("ENTER DB " + step + " for " + ms + "ms");
                Thread.sleep(ms);
                log("LEAVING DB " + step);
            } finally {
                dbSemaphore.release();
            }
        }

        void log(String msg) {
            System.out.printf("[%tT] Thread %2d: %s%n", System.currentTimeMillis(), id, msg);
        }
    }
}