package mujica.netty.http;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.junit.Assert;
import org.junit.Test;

@CodeHistory(date = "2026/11/7")
public class DecodedRangeRequestTest {

    private void caseAround(@NotNull String in, @NotNull String out) {
        final DecodedRangeRequest request = DecodedRangeRequest.parse(in);
        Assert.assertEquals(out, request.toString());
    }

    private void caseAround(@NotNull String string) {
        caseAround(string, string);
    }

    @Test
    public void caseAround1() {
        caseAround("bytes=0-0");
        caseAround("bytes=0-1023");
        caseAround("bytes=1-200");
        caseAround("bytes=2147483647-2147483648");
        caseAround("bytes=9223372036854775806-9223372036854775806");
    }

    @Test
    public void caseAround2() {
        caseAround("bytes=0-50,100-150");
        caseAround("bytes=900-");
        caseAround("bytes=-100");
        caseAround("bytes=0-499,900-");
        caseAround("bytes=500-999,-100");
    }

    @Test
    public void caseAround3() {
        caseAround("bytes=0-0 ", "bytes=0-0");
        caseAround(" bytes=0-1023", "bytes=0-1023");
        caseAround(" bytes=30000-40000 ", "bytes=30000-40000");
        caseAround("bytes = 200-999, 2000-2499, 9500-", "bytes=200-999,2000-2499,9500-");
        caseAround("bytes=0-499, -500", "bytes=0-499,-500");
        caseAround("bytes =900-", "bytes=900-");
        caseAround("bytes =-100", "bytes=-100");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad1() {
        caseAround("0-5");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad2() {
        caseAround("bytes=12-10");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad3() {
        caseAround("bytes=7-8-9");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad4() {
        caseAround("bytes=509-510-511");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad5() {
        caseAround("bytes=0-99,,500-599");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad6() {
        caseAround("bytes=0-99,-");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad7() {
        caseAround("bytes=0-99,-,500-");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad8() {
        caseAround("bytes=-20,50-,30--40");
    }

    @Test(expected = RuntimeException.class)
    public void caseBad9() {
        caseAround("bytes=-,2147483647-2147483648");
    }

    private void caseAroundApplyLastIndex(@NotNull String in, long lastIndex, @NotNull String out) {
        final DecodedRangeRequest request = DecodedRangeRequest.parse(in);
        Assert.assertEquals(out, request.toStringApplyLastIndex(lastIndex));
    }

    @Test
    public void caseAroundApplyLastIndex1() {
        caseAroundApplyLastIndex("bytes= 0-0 ", 0L, "bytes=0-0");
        caseAroundApplyLastIndex("bytes = 0-0", 1L, "bytes=0-0");
        caseAroundApplyLastIndex("bytes=0 - 0", 2L, "bytes=0-0");
        caseAroundApplyLastIndex("bytes= 0-1 ", 0L, "bytes=0-0");
        caseAroundApplyLastIndex("bytes = 0-1", 1L, "bytes=0-1");
        caseAroundApplyLastIndex("bytes=0 - 1", 2L, "bytes=0-1");
    }
}
