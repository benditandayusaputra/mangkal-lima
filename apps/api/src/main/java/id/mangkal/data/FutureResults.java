package id.mangkal.data;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

final class FutureResults {

    private FutureResults() {}

    static <T> T join(Future<T> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Base score computation was interrupted", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Base score computation failed", exception.getCause());
        }
    }
}
