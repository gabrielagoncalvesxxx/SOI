import java.util.*;
import java.util.concurrent.*;

public class TriathlonSimulation {
    static final int ATHLETES = 25;
    static final double RUN_DISTANCE = 3000.0;
    static final double BIKE_DISTANCE = 5000.0;
    static final Random rand = new Random();

    static final Semaphore weaponSemaphore = new Semaphore(5);
    static final BlockingQueue<ArrivalRequest> arrivalQueue = new LinkedBlockingQueue<>();
    static final CountDownLatch startSignal = new CountDownLatch(1);
    static final List<Athlete> finished = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Triathlon Simulation (25 athletes) ===");
        new Thread(new WeaponDispatcher()).start();

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= ATHLETES; i++) {
            Athlete a = new Athlete(i);
            Thread t = new Thread(a, "Athlete-" + i);
            threads.add(t);
            t.start();
        }

        Thread.sleep(1000);
        System.out.println("LARGADA!");
        startSignal.countDown();

        for (Thread t : threads) t.join();

        List<Athlete> ranking = new ArrayList<>(finished);
        for (int i = 0; i < ranking.size(); i++) {
            int positionPoints = Math.max(10, 250 - i * 10);
            ranking.get(i).finalScore = positionPoints + ranking.get(i).shotsTotal;
        }
        ranking.sort(Comparator.comparingInt((Athlete a) -> a.finalScore).reversed());

        System.out.println("\n=== RANKING FINAL ===");
        System.out.printf("%-6s %-10s %-12s %-12s%n", "Rank", "Athlete", "ShotPts", "FinalScore");
        int rank = 1;
        for (Athlete a : ranking) {
            System.out.printf("%-6d %-10s %-12d %-12d%n", rank++, "A"+a.id, a.shotsTotal, a.finalScore);
        }
    }

    static class WeaponDispatcher implements Runnable {
        public void run() {
            try {
                while (true) {
                    ArrivalRequest req = arrivalQueue.take();
                    weaponSemaphore.acquire();
                    req.signal.release();
                    req.done.acquire();
                    weaponSemaphore.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class ArrivalRequest {
        final Athlete athlete;
        final Semaphore signal = new Semaphore(0);
        final Semaphore done = new Semaphore(0);
        ArrivalRequest(Athlete a) { this.athlete = a; }
    }

    static class Athlete implements Runnable {
        final int id;
        int shotsTotal = 0;
        int finalScore = 0;

        Athlete(int id) { this.id = id; }

        public void run() {
            try {
                startSignal.await();
                double pos = 0;
                while (pos < RUN_DISTANCE) {
                    int advance = 20 + rand.nextInt(6);
                    pos += advance;
                    Thread.sleep(30);
                }
                log("chegou da corrida");
                ArrivalRequest req = new ArrivalRequest(this);
                arrivalQueue.put(req);
                req.signal.acquire();
                log("INICIA TIROS (arma adquirida)");
                int sum = 0;
                for (int s = 1; s <= 3; s++) {
                    int ms = 500 + rand.nextInt(2501);
                    Thread.sleep(ms);
                    int points = rand.nextInt(11);
                    log("tiro " + s + " => " + points + " pontos (durou " + ms + "ms)");
                    sum += points;
                }
                shotsTotal = sum;
                log("FINALIZOU TIROS com " + shotsTotal + " pts");
                req.done.release();
                double bikePos = 0;
                while (bikePos < BIKE_DISTANCE) {
                    int adv = 30 + rand.nextInt(11);
                    bikePos += adv;
                    Thread.sleep(40);
                }
                log("FINALIZOU CICLISMO - prova completa");
                finished.add(this);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        void log(String msg) {
            System.out.printf("[%tT] Athlete %2d: %s%n", System.currentTimeMillis(), id, msg);
        }
    }
}