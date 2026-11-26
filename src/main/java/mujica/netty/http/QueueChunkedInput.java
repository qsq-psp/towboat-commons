package mujica.netty.http;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufHolder;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.FileRegion;
import io.netty.handler.stream.ChunkedInput;
import io.netty.util.ReferenceCounted;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;

@CodeHistory(date = "2026/11/7")
public class QueueChunkedInput implements ChunkedInput<Object> {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueueChunkedInput.class);

    @NotNull
    private final ArrayDeque<Object> queue = new ArrayDeque<>();

    private long length;

    private long progress;

    public QueueChunkedInput() {
        super();
    }

    public void offer(@NotNull ByteBuf byteBuf) {
        queue.offerLast(byteBuf);
        length += byteBuf.readableBytes();
    }

    public void offer(@NotNull ByteBufHolder byteBufHolder) {
        queue.offerLast(byteBufHolder);
        length += byteBufHolder.content().readableBytes();
    }

    public void offer(@NotNull FileRegion fileRegion) {
        queue.offerLast(fileRegion);
        length += fileRegion.count();
    }

    public void offer(@NotNull ChunkedInput<ByteBuf> nestedChunk) {
        queue.offerLast(nestedChunk);
        length += nestedChunk.length();
    }

    @Override
    public boolean isEndOfInput() {
        return queue.isEmpty();
    }

    @Override
    public void close() {
        Object chunk;
        while ((chunk = queue.peekFirst()) != null) {
            if (chunk instanceof ChunkedInput) {
                try {
                    ((ChunkedInput<?>) chunk).close();
                } catch (Exception e) {
                    LOGGER.warn("nested chunk {}", chunk, e);
                }
            } else if (chunk instanceof ReferenceCounted) {
                ((ReferenceCounted) chunk).release();
            } else {
                LOGGER.warn("unexpected chunk type {}", chunk);
            }
        }
    }

    @Deprecated
    @Override
    public Object readChunk(ChannelHandlerContext context) throws Exception {
        return readChunk(context.alloc());
    }

    @Override
    public Object readChunk(ByteBufAllocator allocator) throws Exception {
        Object chunk = queue.peekFirst();
        if (chunk != null) {
            if (chunk instanceof ChunkedInput) {
                ChunkedInput<?> nestedChunk = (ChunkedInput<?>) chunk;
                progress -= nestedChunk.progress();
                chunk = nestedChunk.readChunk(allocator);
                progress += nestedChunk.progress();
                if (nestedChunk.isEndOfInput()) {
                    try {
                        nestedChunk.close();
                    } catch (Exception e) {
                        LOGGER.warn("nested chunk {}", nestedChunk, e);
                    }
                } else {
                    queue.addFirst(nestedChunk);
                }
            } else if (chunk instanceof ByteBuf) {
                progress += ((ByteBuf) chunk).readableBytes();
            } else if (chunk instanceof ByteBufHolder) {
                progress += ((ByteBufHolder) chunk).content().readableBytes();
            } else if (chunk instanceof FileRegion) {
                progress += ((FileRegion) chunk).count();
            } else {
                LOGGER.warn("unexpected chunk type {}", chunk);
            }
        }
        return chunk;
    }

    @Override
    public long length() {
        return length;
    }

    @Override
    public long progress() {
        return progress;
    }
}
