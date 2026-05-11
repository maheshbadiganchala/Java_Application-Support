import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

class BankStatementBatchProcessor {

    // FIX: processedCount++ is not atomic; AtomicInteger prevents lost updates when 10 worker threads increment together.
    private final AtomicInteger processedCount = new AtomicInteger(0);

    public void process(List<StatementRecord> records) {
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (StatementRecord record : records) {
            executor.submit(() -> {
                processRecord(record);
                processedCount.incrementAndGet();   // FIX: Atomic increment makes the counter thread-safe.
            });
        }
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            // FIX: Preserve the interrupt flag if waiting is interrupted, without changing the thread-pool logic.
            Thread.currentThread().interrupt();
        }
    }

    public int getProcessedCount() {
        return processedCount.get();                // FIX: Read the AtomicInteger value safely.
    }
}
