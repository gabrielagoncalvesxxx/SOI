import java.util.Random;
import java.util.concurrent.Semaphore;

public class KitchenSimulation {
    static final int DISHES = 5;
    static final Semaphore deliverSemaphore = new Semaphore(1);
    static final Random rand = new Random();

    public static void main(String[] args) {
        System.out.println("=== Kitchen Simulation (5 dishes) ===");
        for (int i = 1; i <= DISHES; i++) {
            new Dish(i).start();
        }
    }

    static class Dish extends Thread {
        int id;
        public Dish(int id) { this.id = id; setName("Dish-" + id); }

        public void run() {
            try {
                boolean odd = (id % 2 == 1);
                String name = odd ? "Sopa de Cebola" : "Lasanha a Bolonhesa";
                int minMs = odd ? 500 : 600;
                int maxMs = odd ? 800 : 1200;
                int totalMs = minMs + rand.nextInt(maxMs - minMs + 1);

                log("INICIADO: " + name + " (tempo " + totalMs + "ms)");
                int elapsed = 0;
                int tick = 100;
                while (elapsed < totalMs) {
                    Thread.sleep(tick);
                    elapsed += tick;
                    int percent = Math.min(100, (int) Math.round((elapsed / (double) totalMs) * 100));
                    log("PROGRESSO: " + percent + "%");
                }
                log("PRONTO: " + name);
                log("AGUARDANDO ENTREGA (fila)");
                deliverSemaphore.acquire();
                try {
                    log("ENTREGANDO prato (0.5s)");
                    Thread.sleep(500);
                    log("ENTREGA CONCLUÍDA");
                } finally {
                    deliverSemaphore.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        void log(String msg) {
            System.out.printf("[%tT] Dish %d: %s%n", System.currentTimeMillis(), id, msg);
        }
    }
}