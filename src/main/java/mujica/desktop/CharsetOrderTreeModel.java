package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.tree.TreePath;
import java.nio.charset.Charset;
import java.util.*;

@CodeHistory(date = "2026/10/17")
public class CharsetOrderTreeModel extends OrderTreeModel {

    private static final char REPLACEMENT = '\ufffd';

    @CodeHistory(date = "2026/10/19")
    private enum CodecFailureReason {

        CAN_NOT_ENCODE, REPLACEMENT_CHARACTER, CAN_NOT_DISTINGUISH, CAN_NOT_GO_AROUND;

        private static final long serialVersionUID = 0x4B7B25702D67B99FL;
    }

    @CodeHistory(date = "2026/10/18")
    private static class OrdinalItem implements Comparable<OrdinalItem> {

        final int originalIndex;

        final String string;

        @NotNull
        final byte[] encoded;

        OrdinalItem(int originalIndex, String string, @NotNull byte[] encoded) {
            super();
            this.originalIndex = originalIndex;
            this.string = string;
            this.encoded = encoded;
        }

        @Override
        public int compareTo(@NotNull OrdinalItem that) {
            return Arrays.compare(this.encoded, that.encoded);
        }
    }

    @CodeHistory(date = "2026/10/21")
    private static class CodecFailureOrdinalArray extends OrdinalArray {

        @NotNull
        final CodecFailureReason reason;

        CodecFailureOrdinalArray(@NotNull CodecFailureReason reason) {
            super(new int[] {Integer.MAX_VALUE - 0x10 + reason.ordinal()});
            this.reason = reason;
        }

        @Override
        public int hashCode() {
            return reason.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof CodecFailureOrdinalArray && this.reason.equals(((CodecFailureOrdinalArray) obj).reason);
        }

        @NotNull
        @Override
        public String toString() {
            return "[" + reason.name() + "]";
        }
    }

    @CodeHistory(date = "2026/10/17")
    private static class CharsetNode implements Node {

        @NotNull
        final Charset charset;

        @NotNull
        final ArrayList<String> aliasList;

        CharsetNode(@NotNull Charset charset) {
            super();
            this.charset = charset;
            this.aliasList = new ArrayList<>(charset.aliases());
            this.aliasList.sort(null);
        }

        @NotNull
        @Override
        public List<?> getList() {
            return aliasList;
        }

        @NotNull
        public String toString() {
            return charset.name();
        }
    }

    @CodeHistory(date = "2026/10/17")
    private static class PackageNode implements Node, Comparable<PackageNode> {

        @NotNull
        final ArrayList<CharsetNode> charsetList = new ArrayList<>();

        @NotNull
        final String packageName;

        PackageNode(@NotNull String packageName) {
            super();
            this.packageName = packageName;
        }

        void add(@NotNull Charset charset) {
            charsetList.add(new CharsetNode(charset));
        }

        void seal() {
            charsetList.trimToSize();
        }

        boolean pathFor(@NotNull Charset charset, @NotNull List<Object> out) {
            for (CharsetNode charsetNode : charsetList) {
                if (charsetNode.charset.equals(charset)) {
                    out.add(charsetNode);
                    return true;
                }
            }
            return false;
        }

        @NotNull
        @Override
        public List<?> getList() {
            return charsetList;
        }

        @Override
        public int compareTo(@NotNull PackageNode that) {
            return this.packageName.compareTo(that.packageName);
        }

        @NotNull
        public String toString() {
            return packageName;
        }
    }

    @CodeHistory(date = "2026/10/17")
    private static class ContentNode implements Node, Comparable<ContentNode> {

        @NotNull
        final ArrayList<PackageNode> packageList = new ArrayList<>();

        transient Map<String, PackageNode> packageMap = new HashMap<>();

        @NotNull
        final OrdinalArray content;

        ContentNode(@NotNull OrdinalArray content) {
            super();
            this.content = content;
        }

        void add(@NotNull Charset charset) {
            packageMap.computeIfAbsent(charset.getClass().getPackageName(), PackageNode::new).add(charset);
        }

        void seal() {
            packageList.addAll(packageMap.values());
            packageMap = null;
            packageList.sort(null);
            packageList.trimToSize();
            for (PackageNode child : packageList) {
                child.seal();
            }
        }

        boolean pathFor(@NotNull Charset charset, @NotNull List<Object> out) {
            for (PackageNode packageNode : packageList) {
                if (packageNode.pathFor(charset, out)) {
                    out.add(packageNode);
                    return true;
                }
            }
            return false;
        }

        @NotNull
        @Override
        public List<?> getList() {
            return packageList;
        }

        @Override
        public int compareTo(@NotNull ContentNode that) {
            return this.content.compareTo(that.content);
        }

        @NotNull
        @Override
        public String toString() {
            return content.toString();
        }
    }

    @CodeHistory(date = "2026/10/18")
    private static class RootNode implements Node {

        @NotNull
        final ArrayList<ContentNode> contentList = new ArrayList<>();

        transient Map<OrdinalArray, ContentNode> contentMap = new HashMap<>();

        RootNode() {
            super();
        }

        void add(@NotNull Charset charset, @NotNull OrdinalArray content) {
            contentMap.computeIfAbsent(content, ContentNode::new).add(charset);
        }

        void seal() {
            contentList.addAll(contentMap.values());
            contentMap = null;
            contentList.sort(null);
            contentList.trimToSize();
            for (ContentNode child : contentList) {
                child.seal();
            }
        }

        boolean pathFor(@NotNull Charset charset, @NotNull List<Object> out) {
            for (ContentNode contentNode : contentList) {
                if (contentNode.pathFor(charset, out)) {
                    out.add(contentNode);
                    return true;
                }
            }
            return false;
        }

        @NotNull
        @Override
        public List<?> getList() {
            return contentList;
        }

        @NotNull
        @Override
        public String toString() {
            return "[ALL]";
        }
    }

    final RootNode root = new RootNode();

    public CharsetOrderTreeModel(@NotNull Collection<Charset> charsetCollection, @NotNull String chars) {
        super();
        final int length = chars.length();
        final char[] sortedChars = new char[length];
        final OrdinalItem[] ordinalItems = new OrdinalItem[length];
        CHARSETS:
        for (Charset charset : charsetCollection) {
            if (!charset.canEncode()) {
                root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.CAN_NOT_ENCODE));
                continue;
            }
            boolean canGoAround = true;
            for (int index = 0; index < length; index++) {
                String ch = chars.substring(index, index + 1);
                byte[] data = ch.getBytes(charset);
                String chAround = new String(data, charset);
                if (chAround.indexOf(REPLACEMENT) != -1) {
                    root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.REPLACEMENT_CHARACTER));
                    continue CHARSETS;
                }
                if (canGoAround && !ch.equals(chAround)) {
                    canGoAround = false;
                }
                ordinalItems[index] = new OrdinalItem(index, ch, data);
            }
            Arrays.sort(ordinalItems);
            for (int index = 1; index < length; index++) {
                if (ordinalItems[index - 1].compareTo(ordinalItems[index]) == 0) {
                    root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.CAN_NOT_DISTINGUISH));
                    continue CHARSETS;
                }
            }
            if (!canGoAround) {
                root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.CAN_NOT_GO_AROUND));
                continue;
            }
            int[] ordinal = new int[length];
            for (int index = 0; index < length; index++) {
                ordinal[index] = ordinalItems[index].originalIndex;
                sortedChars[index] = ordinalItems[index].string.charAt(0);
            }
            root.add(charset, new ConcatOrdinalArray(ordinal, new String(sortedChars)));
        }
        root.seal();
    }

    public CharsetOrderTreeModel(@NotNull String chars) {
        this(Charset.availableCharsets().values(), chars);
    }

    public CharsetOrderTreeModel(@NotNull Collection<Charset> charsetCollection, @NotNull String[] segments) {
        super();
        final int length = segments.length;
        final OrdinalItem[] ordinalItems = new OrdinalItem[length];
        CHARSETS:
        for (Charset charset : charsetCollection) {
            if (!charset.canEncode()) {
                root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.CAN_NOT_ENCODE));
                continue;
            }
            boolean canGoAround = true;
            for (int index = 0; index < length; index++) {
                String segment = segments[index];
                byte[] data = segment.getBytes(charset);
                String segmentAround = new String(data, charset);
                if (segmentAround.indexOf(REPLACEMENT) != -1) {
                    root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.REPLACEMENT_CHARACTER));
                    continue CHARSETS;
                }
                if (canGoAround && !segment.equals(segmentAround)) {
                    canGoAround = false;
                }
                ordinalItems[index] = new OrdinalItem(index, segment, data);
            }
            Arrays.sort(ordinalItems);
            for (int index = 1; index < length; index++) {
                if (ordinalItems[index - 1].compareTo(ordinalItems[index]) == 0) {
                    root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.CAN_NOT_DISTINGUISH));
                    continue CHARSETS;
                }
            }
            if (!canGoAround) {
                root.add(charset, new CodecFailureOrdinalArray(CodecFailureReason.CAN_NOT_GO_AROUND));
                continue;
            }
            int[] ordinal = new int[length];
            String[] sortedSegments = new String[length];
            for (int index = 0; index < length; index++) {
                ordinal[index] = ordinalItems[index].originalIndex;
                sortedSegments[index] = ordinalItems[index].string;
            }
            root.add(charset, new SeparatedOrdinalArray(ordinal, sortedSegments));
        }
        root.seal();
    }

    public CharsetOrderTreeModel(@NotNull String[] segments) {
        this(Charset.availableCharsets().values(), segments);
    }

    @Override
    public Object getRoot() {
        return root;
    }

    @Override
    public boolean isLeaf(Object node) {
        return node instanceof String;
    }

    @Nullable
    public TreePath pathFor(@NotNull Charset charset) {
        final ArrayList<Object> list = new ArrayList<>();
        if (root.pathFor(charset, list)) {
            list.add(root);
            int size = list.size();
            Object[] nodes = new Object[size];
            for (Object node : list) {
                nodes[--size] = node;
            }
            return new TreePath(nodes);
        } else {
            return null;
        }
    }
}
