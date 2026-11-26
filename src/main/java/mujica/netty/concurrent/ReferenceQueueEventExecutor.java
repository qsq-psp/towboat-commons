package mujica.netty.concurrent;

import io.netty.channel.DefaultEventLoop;
import io.netty.channel.EventLoopGroup;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.SingleThreadEventExecutor;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;

@CodeHistory(date = "2022/7/28", project = "infrastructure")
@CodeHistory(date = "2025/12/26", name = "ReferenceQueueEventLoop")
@CodeHistory(date = "2026/10/31")
public class ReferenceQueueEventExecutor<T> extends SingleThreadEventExecutor {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReferenceQueueEventExecutor.class);

    @NotNull
    private final ReferenceQueue<T> queue = new ReferenceQueue<>();

    @NotNull
    private final Consumer<Reference<? extends T>> consumer;

    public ReferenceQueueEventExecutor() {
        this(null, new DefaultThreadFactory(DefaultEventLoop.class), ignore -> {});
    }

    public ReferenceQueueEventExecutor(@NotNull Consumer<Reference<? extends T>> consumer) {
        this(null, new DefaultThreadFactory(DefaultEventLoop.class), consumer);
    }

    public ReferenceQueueEventExecutor(@NotNull ThreadFactory threadFactory) {
        this(null, threadFactory, ignore -> {});
    }

    public ReferenceQueueEventExecutor(@Nullable EventLoopGroup parent) {
        this(parent, new DefaultThreadFactory(DefaultEventLoop.class), ignore -> {});
    }

    public ReferenceQueueEventExecutor(@NotNull Executor executor) {
        this(null, executor, ignore -> {});
    }

    public ReferenceQueueEventExecutor(@Nullable EventLoopGroup parent, @NotNull ThreadFactory threadFactory,
                                       @NotNull Consumer<Reference<? extends T>> consumer) {
        super(parent, threadFactory, true);
        this.consumer = consumer;
    }

    public ReferenceQueueEventExecutor(@Nullable EventLoopGroup parent, @NotNull Executor executor,
                                       @NotNull Consumer<Reference<? extends T>> consumer) {
        super(parent, executor, true);
        this.consumer = consumer;
    }

    @Override
    protected void wakeup(boolean inEventLoop) {
        if (!inEventLoop) {
            (new WakeupSignal<>(null, queue)).enqueue(); // null referent will never enqueue automatically, but we can enqueue it by calling the method, it will enqueue immediately
        }
    }

    @Override
    protected void run() {
        while (!confirmShutdown()) {
            Reference<? extends T> reference = null;
            try {
                long deadline = nextScheduledTaskDeadlineNanos();
                if (deadline == -1L) { // no task is scheduled
                    reference = queue.remove(); // block
                } else {
                    deadline = deadlineToDelayNanos(deadline + 995000L) / 1000000L;
                    if (deadline <= 0L) {
                        reference = queue.poll(); // return immediately
                    } else {
                        reference = queue.remove(deadline);
                    }
                }
            } catch (InterruptedException e) {
                LOGGER.debug("interrupted", e);
            }
            if (reference != null && !(reference instanceof WakeupSignal)) {
                consumer.accept(reference);
                continue;
            }
            runAllTasks(0);
        }
    }
}
