package cinema.server;

import cinema.common.BookingRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.PriorityBlockingQueue;

public class BookingRequestScheduler {
    private final PriorityBlockingQueue<BookingRequest> queue = new PriorityBlockingQueue<>();
    private final List<BookingRequest> history = java.util.Collections.synchronizedList(new ArrayList<>());

    public BookingRequest schedule(BookingRequest request) {
        queue.add(request);
        BookingRequest next = queue.poll();
        if (next != null) {
            next.setStatus("PROCESSING");
            history.add(next);
        }
        return next;
    }

    public void markCompleted(BookingRequest request, boolean success) {
        request.setStatus(success ? "COMPLETED" : "FAILED");
    }

    public List<String> recentHistory() {
        synchronized (history) {
            return history.stream()
                    .sorted(Comparator.comparing(BookingRequest::getTimestamp).reversed())
                    .limit(12)
                    .map(BookingRequest::toString)
                    .toList();
        }
    }
}

