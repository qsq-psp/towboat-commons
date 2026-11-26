package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.text.Collator;
import java.util.*;

@CodeHistory(date = "2026/11/2")
public class CollationOrderTreeModel extends OrderTreeModel {

    @CodeHistory(date = "2026/11/13")
    private enum Strength {

        PRIMARY(Collator.PRIMARY),
        SECONDARY(Collator.SECONDARY),
        TERTIARY(Collator.TERTIARY),
        IDENTICAL(Collator.IDENTICAL);

        private static final long serialVersionUID = 0x21AFD8C49FBFBFBEL;

        final int value;

        @NotNull
        final String string;

        Strength(int value) {
            this.value = value;
            this.string = name().toLowerCase() + "(" + value + ")"; // okay to call name() in constructor
        }

        @Override
        @NotNull
        public String toString() {
            return string;
        }
    }

    @CodeHistory(date = "2026/11/5")
    private static class CollateItem {

        final int originalIndex;

        final String string;

        private CollateItem(int originalIndex, String string) {
            super();
            this.originalIndex = originalIndex;
            this.string = string;
        }
    }

    @CodeHistory(date = "2026/11/5")
    private static class CollateItemComparator implements Comparator<CollateItem> {

        @NotNull
        final Collator collator;

        CollateItemComparator(@NotNull Collator collator) {
            super();
            this.collator = collator;
        }

        @Override
        public int compare(@NotNull CollateItem a, @NotNull CollateItem b) {
            final int sign = collator.compare(a.string, b.string);
            if (sign != 0) {
                return sign;
            }
            return Integer.compare(a.originalIndex, b.originalIndex);
        }
    }

    @CodeHistory(date = "2026/11/10")
    private static class CollatorWithLocales implements Comparable<CollatorWithLocales> {

        @NotNull
        final Collator collator;

        final int minLocaleIndex;

        transient List<Locale> localeList = new ArrayList<>();

        @NotNull
        String localeListString = "";

        CollatorWithLocales(@NotNull Collator collator, int minLocaleIndex) {
            super();
            this.collator = collator;
            this.minLocaleIndex = minLocaleIndex;
        }

        void add(@NotNull Locale locale) {
            localeList.add(locale);
        }

        void seal() {
            final StringBuilder sb = new StringBuilder();
            boolean subsequent = false;
            for (Locale locale : localeList) {
                if (subsequent) {
                    sb.append(", ");
                }
                if (Locale.ROOT.equals(locale)) {
                    sb.append("(root)");
                } else {
                    sb.append(locale);
                }
                subsequent = true;
            }
            localeListString = sb.toString();
            localeList = null;
        }

        @Override
        public int compareTo(@NotNull CollatorWithLocales that) {
            return Integer.compare(this.minLocaleIndex, that.minLocaleIndex);
        }

        @Override
        public int hashCode() {
            return collator.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof CollatorWithLocales && this.collator.equals(((CollatorWithLocales) obj).collator);
        }

        @Override
        @NotNull
        public String toString() {
            return localeListString;
        }
    }

    @NotNull
    private static Collection<CollatorWithLocales> collatorWithLocales() {
        final ArrayList<Locale> localeList = LocaleContentTreesPane.filterLocales(Collator.getAvailableLocales());
        final int localeCount = localeList.size();
        final Map<Collator, CollatorWithLocales> map = new HashMap<>();
        for (int index = 0; index < localeCount; index++) {
            Locale locale = localeList.get(index);
            int minLocaleIndex = index;
            map.computeIfAbsent(
                    Collator.getInstance(locale), collator -> new CollatorWithLocales(collator, minLocaleIndex)
            ).add(locale);
        }
        final Collection<CollatorWithLocales> values = map.values();
        for (CollatorWithLocales value : values) {
            value.seal();
        }
        return values;
    }

    @CodeHistory(date = "2026/11/4")
    private static class CollatorNode implements Node, Comparable<CollatorNode> {

        @NotNull
        final CollatorWithLocales collator;

        @NotNull
        final ArrayList<Strength> strengthList;

        CollatorNode(@NotNull CollatorWithLocales collator) {
            super();
            this.collator = collator;
            this.strengthList = new ArrayList<>(Collator.IDENTICAL + 1);
        }

        void add(Strength strength) {
            strengthList.add(strength);
        }

        @NotNull
        @Override
        public List<?> getList() {
            return strengthList;
        }

        @Override
        public int compareTo(@NotNull CollatorNode that) {
            return this.collator.compareTo(that.collator);
        }

        @NotNull
        public String toString() {
            return collator.toString();
        }
    }

    @CodeHistory(date = "2026/11/4")
    private static class ContentNode implements Node, Comparable<ContentNode> {

        @NotNull
        final ArrayList<CollatorNode> collatorList = new ArrayList<>();

        transient Map<Collator, CollatorNode> collatorMap = new HashMap<>();

        @NotNull
        final OrdinalArray content;

        ContentNode(@NotNull OrdinalArray content) {
            super();
            this.content = content;
        }

        void add(@NotNull CollatorWithLocales collatorWithLocales, Strength strength) {
            collatorMap.computeIfAbsent(
                    collatorWithLocales.collator, collator -> new CollatorNode(collatorWithLocales)
            ).add(strength);
        }

        void seal() {
            collatorList.addAll(collatorMap.values());
            collatorMap = null;
            collatorList.sort(null);
            collatorList.trimToSize();
        }

        @NotNull
        @Override
        public List<?> getList() {
            return collatorList;
        }

        @Override
        public int compareTo(@NotNull ContentNode that) {
            return this.content.compareTo(that.content);
        }

        @Override
        @NotNull
        public String toString() {
            return content.toString();
        }
    }

    @CodeHistory(date = "2026/11/6")
    private static class RootNode implements Node {

        @NotNull
        final ArrayList<ContentNode> contentList = new ArrayList<>();

        transient Map<OrdinalArray, ContentNode> contentMap = new HashMap<>();

        RootNode() {
            super();
        }

        void add(@NotNull CollatorWithLocales collatorWithLocales, Strength strength, @NotNull OrdinalArray content) {
            contentMap.computeIfAbsent(content, ContentNode::new).add(collatorWithLocales, strength);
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

    public CollationOrderTreeModel(@NotNull String chars) {
        super();
        final int length = chars.length();
        final char[] sortedChars = new char[length];
        final CollateItem[] collateItems = new CollateItem[length];
        final Strength[] strengths = Strength.values();
        for (CollatorWithLocales collatorWithLocales : collatorWithLocales()) {
            for (int index = 0; index < length; index++) {
                collateItems[index] = new CollateItem(index, chars.substring(index, index + 1));
            }
            CollateItemComparator comparator = new CollateItemComparator(collatorWithLocales.collator);
            for (Strength strength : strengths) {
                Arrays.sort(collateItems, comparator);
                int[] ordinal = new int[length];
                for (int index = 0; index < length; index++) {
                    ordinal[index] = collateItems[index].originalIndex;
                    sortedChars[index] = collateItems[index].string.charAt(0);
                }
                root.add(collatorWithLocales, strength, new ConcatOrdinalArray(ordinal, new String(sortedChars)));
            }
        }
        root.seal();
    }

    @Override
    public Object getRoot() {
        return root;
    }

    @Override
    public boolean isLeaf(Object node) {
        return node instanceof Strength;
    }

    // public TreePath pathFor()
}
