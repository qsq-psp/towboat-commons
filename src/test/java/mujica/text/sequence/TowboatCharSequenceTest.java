package mujica.text.sequence;

import mujica.reflect.modifier.CodeHistory;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

@SuppressWarnings("SpellCheckingInspection")
@CodeHistory(date = "2023/10/20", project = "Ultramarine", name = "TowboatCharSequenceTest")
@CodeHistory(date = "2026/3/15")
public class TowboatCharSequenceTest {

    @Test
    public void caseCommonPrefixLength() {
        assertEquals(0, TowboatCharSequence.commonPrefixLength("", ""));
        assertEquals(0, TowboatCharSequence.commonPrefixLength("face", ""));
        assertEquals(0, TowboatCharSequence.commonPrefixLength("face", "book"));
        assertEquals(0, TowboatCharSequence.commonPrefixLength("+---", "---"));
        assertEquals(1, TowboatCharSequence.commonPrefixLength("utility", "user"));
        assertEquals(1, TowboatCharSequence.commonPrefixLength("append", "abandon"));
        assertEquals(2, TowboatCharSequence.commonPrefixLength("++v", "++xy"));
        assertEquals(3, TowboatCharSequence.commonPrefixLength("!!!", "!!!"));
        assertEquals(3, TowboatCharSequence.commonPrefixLength("...", "...*"));
        assertEquals(3, TowboatCharSequence.commonPrefixLength("phalanx", "phantasm"));
        assertEquals(0, TowboatCharSequence.commonPrefixLength("编码器", "报警器"));
        assertEquals(0, TowboatCharSequence.commonPrefixLength("高锰酸钾", "聚氯乙烯"));
        assertEquals(2, TowboatCharSequence.commonPrefixLength("玻璃窗", "玻璃杯"));
    }

    @Test
    public void caseCommonSuffixLength() {
        assertEquals(0, TowboatCharSequence.commonSuffixLength("", ""));
        assertEquals(0, TowboatCharSequence.commonSuffixLength("work", ""));
        assertEquals(0, TowboatCharSequence.commonSuffixLength("work", "sheet"));
        assertEquals(0, TowboatCharSequence.commonSuffixLength("pig", "piggy"));
        assertEquals(1, TowboatCharSequence.commonSuffixLength("people", "taste"));
        assertEquals(2, TowboatCharSequence.commonSuffixLength("lonely", "suddenly"));
        assertEquals(3, TowboatCharSequence.commonSuffixLength("lonely", "lovely"));
        assertEquals(3, TowboatCharSequence.commonSuffixLength(":/:", ":/:"));
        assertEquals(4, TowboatCharSequence.commonSuffixLength("enable", "formidable"));
        assertEquals(4, TowboatCharSequence.commonSuffixLength("pipette", "etiquette"));
        assertEquals(5, TowboatCharSequence.commonSuffixLength("pharmacology", "seismology"));
        assertEquals(0, TowboatCharSequence.commonSuffixLength("大熊猫", "海南菠萝"));
        assertEquals(1, TowboatCharSequence.commonSuffixLength("三文鱼", "鲤鱼"));
        assertEquals(2, TowboatCharSequence.commonSuffixLength("垃圾", "可回收垃圾"));
    }

    @Test
    public void casePrefixKMP() {
        assertArrayEquals(new int[] {0, 0, 0, 1, 2, 3, 0}, TowboatCharSequence.prefixKMP("abcabcd"));
        assertArrayEquals(new int[] {0, 1, 0, 1, 2, 2, 3}, TowboatCharSequence.prefixKMP("aabaaab"));
    }

    @Test
    public void casePrefixZ() {
        assertArrayEquals(new int[] {0, 4, 3, 2, 1}, TowboatCharSequence.prefixZ("aaaaa"));
        assertArrayEquals(new int[] {0, 2, 1, 0, 2, 1, 0}, TowboatCharSequence.prefixZ("aaabaab"));
        assertArrayEquals(new int[] {0, 0, 1, 0, 3, 0, 1}, TowboatCharSequence.prefixZ("abacaba"));
    }

    @Test
    public void caseTrimReversed() {
        assertEquals("fo tol", (new CharReversedCharSequence("lot of")).trim().toString());
        assertEquals("nat soc nis", (new CharReversedCharSequence("sin cos tan")).trim().toString());
        assertEquals("/.", (new CharReversedCharSequence("./\n")).trim().toString());
        assertEquals("--", (new CharReversedCharSequence("\n--")).trim().toString());
        assertEquals("", (new CharReversedCharSequence(" ")).trim().toString());
        assertEquals(")(", (new CharReversedCharSequence(" ()")).trim().toString());
        assertEquals("] [", (new CharReversedCharSequence(" [ ] ")).trim().toString());
        assertEquals("市汉武", (new CharReversedCharSequence("武汉市")).trim().toString());
        assertEquals("源资生再可", (new CharReversedCharSequence("    可再生资源")).trim().toString());
        assertEquals("敌无", (new CharReversedCharSequence("\r\n无敌\r\n")).trim().toString());
    }

    @Test
    public void caseStripReversed() {
        assertEquals("pu mus", (new CharReversedCharSequence("sum up")).strip().toString());
        assertEquals("pxe gol", (new CharReversedCharSequence("log exp")).strip().toString());
        assertEquals("//:", (new CharReversedCharSequence("://\t")).strip().toString());
        assertEquals("A&", (new CharReversedCharSequence("\n&A")).strip().toString());
        assertEquals("", (new CharReversedCharSequence("  \n")).strip().toString());
        assertEquals("65", (new CharReversedCharSequence(" 56")).strip().toString());
        assertEquals("1004", (new CharReversedCharSequence(" 4001 ")).strip().toString());
        assertEquals("40.0", (new CharReversedCharSequence("0.04 ")).strip().toString());
    }
}
