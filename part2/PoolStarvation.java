package part2;

import java.util.concurrent.*;

/**
 *
 * ЗАДАНИЕ. Решить две задачи:
 * 1. задача из nested() не выполняется за заданное время.
 * 2. в методе lostException() не видна реальная причина исключения

 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ:
 * результат: 43",
 * "причина: java.lang.IllegalStateException: сломалось",
 * "ИТОГ: OK".
 */
public class PoolStarvation {

    static final int TIMEOUT_MS = 2000;

    public static void main(String[] args) throws Exception {
        boolean nestedOk = nested();
        boolean lostOk = lostException();
        System.out.println(nestedOk && lostOk ? "ИТОГ: OK" : "ИТОГ: ПРОВАЛ");
    }

    static boolean nested() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        try {
            Future<Integer> outer = pool.submit(() -> {
                int inner = 42;
                return inner + 1;
            });
            try {
                int result = outer.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
                System.out.println("результат: " + result);
                return result == 43;
            } catch (TimeoutException e) {
                System.out.println("задача не завершилась за " + TIMEOUT_MS + " мс:"
                        + " единственный поток пула ждёт подзадачу, которую сам же должен выполнить");
                outer.cancel(true);
                return false;
            }
        } finally {
            pool.shutdownNow();
        }
    }

    static boolean lostException() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        try {
            Future<?> future = pool.submit(() -> {
                throw new IllegalStateException("сломалось");
            });
            try {
                future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
                return false;
            } catch (ExecutionException e) {
                System.out.println("причина: " + e.getCause());
                return e.getCause() instanceof IllegalStateException;
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
