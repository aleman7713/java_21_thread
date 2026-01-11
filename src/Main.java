import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        String[] texts = new String[25];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("aab", 30_000);
        }

        long startTs = System.currentTimeMillis(); // start time
        int globalMaxSize = 0;

        // Создаём пул потоков фиксированного размера
        List<Future<Integer>> threads = new ArrayList<>();
        final ExecutorService threadPool = Executors.newFixedThreadPool(10);

        for (String text : texts) {

            // Создаём задачу с результатом типа Integer
            Callable<Integer> thread = () -> {

                int maxSize = 0;
                for (int i = 0; i < text.length(); i++) {
                    for (int j = 0; j < text.length(); j++) {
                        if (i >= j) {
                            continue;
                        }
                        boolean bFound = false;
                        for (int k = i; k < j; k++) {
                            if (text.charAt(k) == 'b') {
                                bFound = true;
                                break;
                            }
                        }
                        if (!bFound && maxSize < j - i) {
                            maxSize = j - i;
                        }
                    }
                }
                System.out.println(text.substring(0, 100) + " -> " + maxSize);
                
                return maxSize;
            };

            Future<Integer> future = threadPool.submit(thread);
            threads.add(future);
        }

        // Ожидаем завершения всех потоков
        for (Future<Integer> thread : threads) {
            int localMax = thread.get(); // зависаем, ждём когда поток объект которого лежит в thread завершится
            if (localMax > globalMaxSize)
                globalMaxSize = localMax;
        }

        // Завершаем работу пула потоков
        threadPool.shutdown();

        System.out.println("Result: " + globalMaxSize);

        long endTs = System.currentTimeMillis(); // end time
        System.out.println("Time: " + (endTs - startTs) + "ms");
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}