package bank;

import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class SequenceIdGenerator implements IdGenerator {
    private final AtomicLong seq = new AtomicLong(1);
    public long nextId() { return seq.getAndIncrement(); }
}