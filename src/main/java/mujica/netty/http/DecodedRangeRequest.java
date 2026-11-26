package mujica.netty.http;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.DefaultFileRegion;
import io.netty.channel.FileRegion;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.stream.ChunkedFile;
import io.netty.handler.stream.ChunkedNioFile;
import io.netty.util.CharsetUtil;
import io.netty.util.internal.PlatformDependent;
import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.Index;
import mujica.reflect.modifier.ReferencePage;
import mujica.text.sequence.SlicedCharSequence;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

@CodeHistory(date = "2026/11/4")
@ReferencePage(title = "HTTP range requests", href = "https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Range_requests")
@ReferencePage(title = "Range header", href = "https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Range")
public class DecodedRangeRequest {

    private static final Logger LOGGER = LoggerFactory.getLogger(DecodedRangeRequest.class);

    @NotNull
    public static DecodedRangeRequest parse(@NotNull CharSequence requestRangeHeader) throws RuntimeException {
        final int length = requestRangeHeader.length();
        DecodedRangeRequest rangeRequest = null;
        int index = 0;
        while (index < length) {
            if (requestRangeHeader.charAt(index) == '=') {
                rangeRequest = new DecodedRangeRequest((new SlicedCharSequence(requestRangeHeader, 0, index)).trim().toString());
                index++;
                break;
            } else {
                index++;
            }
        }
        if (rangeRequest == null) {
            throw new IllegalArgumentException();
        }
        int mark = index;
        while (true) {
            CharSequence start = null;
            while (index < length) {
                if (requestRangeHeader.charAt(index) == '-') {
                    start = (new SlicedCharSequence(requestRangeHeader, mark, index)).trim();
                    index++;
                    mark = index;
                    break;
                } else {
                    index++;
                }
            }
            if (start == null) {
                start = (new SlicedCharSequence(requestRangeHeader, mark, index)).trim();
                if (start.length() != 0) {
                    throw new IllegalArgumentException();
                }
                break;
            }
            while (index < length) {
                if (requestRangeHeader.charAt(index) == ',') {
                    break;
                } else {
                    index++;
                }
            }
            CharSequence end = (new SlicedCharSequence(requestRangeHeader, mark, index)).trim();
            rangeRequest.intervalList.add(new Interval(start, end));
            if (index < length) {
                index++;
                mark = index;
            } else {
                break;
            }
        }
        if (rangeRequest.intervalList.isEmpty()) {
            throw new IllegalArgumentException();
        }
        return rangeRequest;
    }

    @CodeHistory(date = "2026/11/4")
    private static class Interval implements Comparable<Interval> {

        @Index
        final Long startIndex;

        @Index
        final Long endIndex;

        Interval(@Nullable Long startIndex, @Nullable Long endIndex) throws IllegalArgumentException {
            super();
            if (startIndex != null && startIndex < 0L) {
                throw new IllegalArgumentException("negative start index");
            }
            if (endIndex != null && endIndex < 0L) {
                throw new IllegalArgumentException("negative end index");
            }
            if (startIndex == null && endIndex == null) {
                throw new IllegalArgumentException("start and end both vacant");
            }
            if (startIndex != null && endIndex != null && startIndex > endIndex) {
                throw new IllegalArgumentException("start is larger than end");
            }
            this.startIndex = startIndex;
            this.endIndex = endIndex;
        }

        Interval(@NotNull CharSequence start, @NotNull CharSequence end) throws RuntimeException {
            this(parseLong(start), parseLong(end));
        }

        private static Long parseLong(@NotNull CharSequence charSequence) throws NumberFormatException {
            final int length = charSequence.length();
            if (length != 0) {
                return Long.parseLong(charSequence, 0, length, 10);
            } else {
                return null;
            }
        }

        private static int compareStart(@Nullable Long thisStart, @Nullable Long thatStart) {
            if (thisStart == null) {
                if (thatStart == null) {
                    return 0;
                } else {
                    return -1;
                }
            } else {
                if (thatStart == null) {
                    return 1;
                } else {
                    return Long.compare(thisStart, thatStart);
                }
            }
        }

        private static int compareEnd(@Nullable Long thisEnd, @Nullable Long thatEnd) {
            if (thisEnd == null) {
                if (thatEnd == null) {
                    return 0;
                } else {
                    return 1;
                }
            } else {
                if (thatEnd == null) {
                    return -1;
                } else {
                    return Long.compare(thisEnd, thatEnd);
                }
            }
        }

        @Override
        public int compareTo(@NotNull Interval that) {
            final int sign = compareStart(this.startIndex, that.startIndex);
            if (sign != 0) {
                return sign;
            }
            return compareEnd(this.endIndex, that.endIndex);
        }

        @NotNull
        Interval applyLastIndex(long lastIndex) {
            if (startIndex != null) {
                if (endIndex != null) {
                    if (startIndex <= lastIndex) {
                        if (endIndex <= lastIndex) {
                            return this;
                        } else {
                            LOGGER.debug("apply clamp {} to {}", lastIndex, this);
                            return new Interval(startIndex, lastIndex);
                        }
                    } else {
                        return new Interval(0L, 0L);
                    }
                } else {
                    LOGGER.debug("apply default last index {} to {}", lastIndex, this);
                    return new Interval(startIndex, lastIndex);
                }
            } else {
                if (endIndex != null) {
                    if (endIndex <= lastIndex) {
                        LOGGER.debug("apply {} to suffix length {}", lastIndex, this);
                        return new Interval(lastIndex - endIndex, lastIndex);
                    } else {
                        LOGGER.debug("apply clamp {} to suffix length {}", lastIndex, this);
                        return new Interval(0L, lastIndex);
                    }
                } else {
                    LOGGER.debug("apply full interval {}", lastIndex);
                    return new Interval(0L, lastIndex);
                }
            }
        }

        @NotNull
        Interval applyTotalLength(long totalLength) {
            return applyLastIndex(totalLength - 1L);
        }

        @NotNull
        ByteBuf slice(@NotNull ByteBuf byteBuf) {
            final long index = byteBuf.readerIndex() + startIndex;
            final long length = endIndex - startIndex + 1L;
            if (0L <= index && index <= Integer.MAX_VALUE && 0L <= length && length <= Integer.MAX_VALUE) {
                return byteBuf.retainedSlice((int) index, (int) length); // also throws IndexOutOfBoundsException
            } else {
                throw new IndexOutOfBoundsException();
            }
        }

        @NotNull
        FileRegion slice(@NotNull File file) {
            return new DefaultFileRegion(file, startIndex, endIndex - startIndex + 1L);
        }

        @NotNull
        FileRegion slice(@NotNull FileChannel channel) {
            return new DefaultFileRegion(channel, startIndex, endIndex - startIndex + 1L);
        }

        @NotNull
        ChunkedFile slice(@NotNull File file, int chunkSize) throws IOException {
            return new ChunkedFile(new RandomAccessFile(file, "r"), startIndex, endIndex - startIndex + 1L, chunkSize);
        }

        @NotNull
        ChunkedNioFile slice(@NotNull FileChannel channel, int chunkSize) throws IOException {
            return new ChunkedNioFile(channel, startIndex, endIndex - startIndex + 1L, chunkSize);
        }

        /*
        void append(@NotNull StringBuilder sb, long lastIndex) {
            if (startIndex != null) {
                sb.append((long) startIndex).append('-');
                if (endIndex != null) {
                    lastIndex = Math.min(lastIndex, endIndex);
                }
                sb.append(lastIndex);
            } else if (endIndex != null) {
                sb.append(Math.max(0L, lastIndex - endIndex + 1L)).append('-').append(lastIndex);
            } else {
                sb.append('-');
            }
        }
        //*/

        void append(@NotNull StringBuilder sb) {
            if (startIndex != null) {
                sb.append((long) startIndex);
            }
            sb.append('-');
            if (endIndex != null) {
                sb.append((long) endIndex);
            }
        }

        @NotNull
        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder();
            append(sb);
            return sb.toString();
        }
    }

    @NotNull
    private final List<Interval> intervalList = new ArrayList<>();

    @NotNull
    private String unit;

    public DecodedRangeRequest(@NotNull String unit) {
        super();
        this.unit = unit;
    }

    public DecodedRangeRequest() {
        this("bytes");
    }

    @NotNull
    public String getUnit() {
        return unit;
    }

    public void setUnit(@NotNull String unit) {
        this.unit = unit;
    }

    public void checkUnit() {
        if (!"bytes".equals(unit)) {
            throw new IllegalArgumentException();
        }
    }

    public void addInterval(@Nullable @Index Long startIndex, @Nullable @Index Long endIndex) {
        intervalList.add(new Interval(startIndex, endIndex));
    }

    public boolean hasIdenticalIntervals() {
        return false; // check and log
    }

    public boolean hasOverlapIntervals() {
        return false; // check and log
    }

    @NotNull
    public ByteBuf apply1(@NotNull ByteBuf byteBuf, @NotNull HttpHeaders headers) {
        final int totalLength = byteBuf.readableBytes();
        Interval interval = intervalList.get(0);
        headers.set(HttpHeaderNames.CONTENT_RANGE, unit + " " + interval + "/" + totalLength);
        return interval.applyTotalLength(totalLength).slice(byteBuf);
    }

    @NotNull
    public QueueChunkedInput applyN(@NotNull ByteBuf byteBuf, @NotNull String contentType, @NotNull String multipartBoundary) {
        final int totalLength = byteBuf.readableBytes();
        final QueueChunkedInput queue = new QueueChunkedInput();
        for (Interval interval : intervalList) {
            ByteBuf header = byteBuf.alloc().buffer();
            header.writeCharSequence("--" + multipartBoundary + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_TYPE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + contentType + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_RANGE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + unit + " " + interval + "/" + totalLength + "\r\n\r\n", CharsetUtil.US_ASCII);
            queue.offer(header);
            queue.offer(interval.applyTotalLength(totalLength).slice(byteBuf));
        }
        ByteBuf footer = byteBuf.alloc().buffer();
        footer.writeCharSequence("--" + multipartBoundary + "--", CharsetUtil.US_ASCII);
        queue.offer(footer);
        return queue;
    }

    @NotNull
    public Object apply(@NotNull ByteBuf byteBuf, @NotNull String contentType, @NotNull HttpHeaders headers) {
        final int listSize = intervalList.size();
        if (listSize == 0) {
            throw new IllegalArgumentException();
        }
        if (listSize == 1) {
            headers.set(HttpHeaderNames.CONTENT_TYPE, contentType);
            return apply1(byteBuf, headers);
        }
        return applyN(byteBuf, contentType, Long.toHexString(PlatformDependent.threadLocalRandom().nextLong()));
    }

    @NotNull
    public FileRegion apply1(@NotNull File file, @NotNull HttpHeaders headers) {
        final long totalLength = file.length();
        Interval interval = intervalList.get(0);
        headers.set(HttpHeaderNames.CONTENT_RANGE, unit + " " + interval + "/" + totalLength);
        return interval.applyTotalLength(totalLength).slice(file);
    }

    @NotNull
    public QueueChunkedInput applyN(@NotNull File file, @NotNull String contentType, @NotNull String multipartBoundary, @NotNull ByteBufAllocator allocator) {
        final long totalLength = file.length();
        final QueueChunkedInput queue = new QueueChunkedInput();
        for (Interval interval : intervalList) {
            ByteBuf header = allocator.ioBuffer();
            header.writeCharSequence("--" + multipartBoundary + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_TYPE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + contentType + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_RANGE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + unit + " " + interval + "/" + totalLength + "\r\n\r\n", CharsetUtil.US_ASCII);
            queue.offer(header);
            queue.offer(interval.applyTotalLength(totalLength).slice(file));
        }
        ByteBuf footer = allocator.ioBuffer();
        footer.writeCharSequence("--" + multipartBoundary + "--", CharsetUtil.US_ASCII);
        queue.offer(footer);
        return queue;
    }

    @NotNull
    public Object apply(@NotNull File file, @NotNull String contentType, @NotNull HttpHeaders headers, @NotNull ByteBufAllocator allocator) {
        final int listSize = intervalList.size();
        if (listSize == 0) {
            throw new IllegalArgumentException();
        }
        if (listSize == 1) {
            headers.set(HttpHeaderNames.CONTENT_TYPE, contentType);
            return apply1(file, headers);
        }
        return applyN(file, contentType, Long.toHexString(PlatformDependent.threadLocalRandom().nextLong()), allocator);
    }

    @NotNull
    public FileRegion apply1(@NotNull FileChannel channel, @NotNull HttpHeaders headers) throws IOException {
        final long totalLength = channel.size();
        Interval interval = intervalList.get(0);
        headers.set(HttpHeaderNames.CONTENT_RANGE, unit + " " + interval + "/" + totalLength);
        return interval.applyTotalLength(totalLength).slice(channel);
    }

    @NotNull
    public QueueChunkedInput applyN(@NotNull FileChannel channel, @NotNull String contentType, @NotNull String multipartBoundary, @NotNull ByteBufAllocator allocator) throws IOException {
        final long totalLength = channel.size();
        final QueueChunkedInput queue = new QueueChunkedInput();
        for (Interval interval : intervalList) {
            ByteBuf header = allocator.ioBuffer();
            header.writeCharSequence("--" + multipartBoundary + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_TYPE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + contentType + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_RANGE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + unit + " " + interval + "/" + totalLength + "\r\n\r\n", CharsetUtil.US_ASCII);
            queue.offer(header);
            queue.offer(interval.applyTotalLength(totalLength).slice(channel));
        }
        ByteBuf footer = allocator.ioBuffer();
        footer.writeCharSequence("--" + multipartBoundary + "--", CharsetUtil.US_ASCII);
        queue.offer(footer);
        return queue;
    }

    @NotNull
    public Object apply(@NotNull FileChannel channel, @NotNull String contentType, @NotNull HttpHeaders headers, @NotNull ByteBufAllocator allocator) throws IOException {
        final int listSize = intervalList.size();
        if (listSize == 0) {
            throw new IllegalArgumentException();
        }
        if (listSize == 1) {
            headers.set(HttpHeaderNames.CONTENT_TYPE, contentType);
            return apply1(channel, headers);
        }
        return applyN(channel, contentType, Long.toHexString(PlatformDependent.threadLocalRandom().nextLong()), allocator);
    }

    @NotNull
    public ChunkedFile apply1(@NotNull File file, @NotNull HttpHeaders headers, int chunkSize) throws IOException {
        final long totalLength = file.length();
        Interval interval = intervalList.get(0);
        headers.set(HttpHeaderNames.CONTENT_RANGE, unit + " " + interval + "/" + totalLength);
        return interval.applyTotalLength(totalLength).slice(file, chunkSize);
    }

    @NotNull
    public QueueChunkedInput applyN(@NotNull File file, @NotNull String contentType, @NotNull String multipartBoundary, @NotNull ByteBufAllocator allocator, int chunkSize) throws IOException {
        final long totalLength = file.length();
        final QueueChunkedInput queue = new QueueChunkedInput();
        for (Interval interval : intervalList) {
            ByteBuf header = allocator.ioBuffer();
            header.writeCharSequence("--" + multipartBoundary + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_TYPE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + contentType + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_RANGE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + unit + " " + interval + "/" + totalLength + "\r\n\r\n", CharsetUtil.US_ASCII);
            queue.offer(header);
            queue.offer(interval.applyTotalLength(totalLength).slice(file, chunkSize));
        }
        ByteBuf footer = allocator.ioBuffer();
        footer.writeCharSequence("--" + multipartBoundary + "--", CharsetUtil.US_ASCII);
        queue.offer(footer);
        return queue;
    }

    @NotNull
    public Object apply(@NotNull File file, @NotNull String contentType, @NotNull HttpHeaders headers, @NotNull ByteBufAllocator allocator, int chunkSize) throws IOException {
        final int listSize = intervalList.size();
        if (listSize == 0) {
            throw new IllegalArgumentException();
        }
        if (listSize == 1) {
            headers.set(HttpHeaderNames.CONTENT_TYPE, contentType);
            return apply1(file, headers, chunkSize);
        }
        return applyN(file, contentType, Long.toHexString(PlatformDependent.threadLocalRandom().nextLong()), allocator, chunkSize);
    }

    @NotNull
    public ChunkedNioFile apply1(@NotNull FileChannel channel, @NotNull HttpHeaders headers, int chunkSize) throws IOException {
        final long totalLength = channel.size();
        Interval interval = intervalList.get(0);
        headers.set(HttpHeaderNames.CONTENT_RANGE, unit + " " + interval + "/" + totalLength);
        return interval.applyTotalLength(totalLength).slice(channel, chunkSize);
    }

    @NotNull
    public QueueChunkedInput applyN(@NotNull FileChannel channel, @NotNull String contentType, @NotNull String multipartBoundary, @NotNull ByteBufAllocator allocator, int chunkSize) throws IOException {
        final long totalLength = channel.size();
        final QueueChunkedInput queue = new QueueChunkedInput();
        for (Interval interval : intervalList) {
            ByteBuf header = allocator.ioBuffer();
            header.writeCharSequence("--" + multipartBoundary + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_TYPE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + contentType + "\r\n", CharsetUtil.US_ASCII);
            header.writeCharSequence(HttpHeaderNames.CONTENT_RANGE, CharsetUtil.US_ASCII);
            header.writeCharSequence(": " + unit + " " + interval + "/" + totalLength + "\r\n\r\n", CharsetUtil.US_ASCII);
            queue.offer(header);
            queue.offer(interval.applyTotalLength(totalLength).slice(channel, chunkSize));
        }
        ByteBuf footer = allocator.ioBuffer();
        footer.writeCharSequence("--" + multipartBoundary + "--", CharsetUtil.US_ASCII);
        queue.offer(footer);
        return queue;
    }

    @NotNull
    public Object apply(@NotNull FileChannel channel, @NotNull String contentType, @NotNull HttpHeaders headers, @NotNull ByteBufAllocator allocator, int chunkSize) throws IOException {
        final int listSize = intervalList.size();
        if (listSize == 0) {
            throw new IllegalArgumentException();
        }
        if (listSize == 1) {
            headers.set(HttpHeaderNames.CONTENT_TYPE, contentType);
            return apply1(channel, headers, chunkSize);
        }
        return applyN(channel, contentType, Long.toHexString(PlatformDependent.threadLocalRandom().nextLong()), allocator, chunkSize);
    }

    void appendApplyLastIndex(@NotNull StringBuilder sb, long lastIndex) {
        sb.append(unit).append('=');
        boolean subsequent = false;
        for (Interval interval : intervalList) {
            if (subsequent) {
                sb.append(',');
            }
            interval.applyLastIndex(lastIndex).append(sb);
            subsequent = true;
        }
    }

    @NotNull
    public String toStringApplyLastIndex(long lastIndex) {
        final StringBuilder sb = new StringBuilder();
        appendApplyLastIndex(sb, lastIndex);
        return sb.toString();
    }

    void append(@NotNull StringBuilder sb) {
        sb.append(unit).append('=');
        boolean subsequent = false;
        for (Interval interval : intervalList) {
            if (subsequent) {
                sb.append(',');
            }
            interval.append(sb);
            subsequent = true;
        }
    }

    @NotNull
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        append(sb);
        return sb.toString();
    }
}
