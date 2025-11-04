package bank;

import java.util.concurrent.atomic.AtomicLong;

public class SequenceIdGenerator implements IdGenerator {
    private final AtomicLong seq = new AtomicLong(1);
    @Override public long nextId() { return seq.getAndIncrement(); }
}
