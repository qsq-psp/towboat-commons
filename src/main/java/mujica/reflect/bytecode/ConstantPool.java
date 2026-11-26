package mujica.reflect.bytecode;

import mujica.ds.any.list.TruncateList;
import mujica.io.stream.IndentWriter;
import mujica.io.stream.LimitedDataInput;
import mujica.algebra.random.RandomContext;
import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.ReferencePage;
import org.jetbrains.annotations.NotNull;

import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.function.IntUnaryOperator;

@CodeHistory(date = "2025/9/13")
@ReferencePage(title = "JVMS12 The Constant Pool", href = "https://docs.oracle.com/javase/specs/jvms/se12/html/jvms-4.html#jvms-4.4")
public class ConstantPool implements ClassFileNode.Independent, IntUnaryOperator {

    private static final long serialVersionUID = 0x3e9ba0cfa68b44adL;

    interface Large {} // occupy two slots

    private final TruncateList<ConstantInfo> list = new TruncateList<>();

    private final HashMap<ConstantInfo, Integer> map = new HashMap<>();

    public ConstantPool() {
        super();
    }

    @Override
    public int groupCount() {
        return 1;
    }

    @NotNull
    @Override
    public Class<? extends ClassFileNode> getGroup(int groupIndex) {
        if (groupIndex == 0) {
            return ConstantInfo.class;
        } else {
            throw new IndexOutOfBoundsException();
        }
    }

    @Override
    public int nodeCount(@NotNull Class<? extends ClassFileNode> group) {
        if (group == ConstantInfo.class) {
            return list.size();
        }  else {
            return 0;
        }
    }

    @NotNull
    @Override
    public ClassFileNode getNode(@NotNull Class<? extends ClassFileNode> group, int nodeIndex) {
        if (group == ConstantInfo.class) {
            return list.get(nodeIndex);
        } else {
            throw new IndexOutOfBoundsException();
        }
    }

    @NotNull
    private static ConstantInfo createByTag(int tag) {
        switch (tag) {
            case Utf8ConstantInfo.TAG:
                return new Utf8ConstantInfo();
            case IntegerConstantInfo.TAG:
                return new IntegerConstantInfo();
            case FloatConstantInfo.TAG:
                return new FloatConstantInfo();
            case LongConstantInfo.TAG:
                return new LongConstantInfo();
            case DoubleConstantInfo.TAG:
                return new DoubleConstantInfo();
            case ClassConstantInfo.TAG:
                return new ClassConstantInfo();
            case StringConstantInfo.TAG:
                return new StringConstantInfo();
            case MemberReferenceConstantInfo.TAG_FIELDREF:
            case MemberReferenceConstantInfo.TAG_METHODREF:
            case MemberReferenceConstantInfo.TAG_INTERFACEMETHODREF:
                return new MemberReferenceConstantInfo(tag);
            case NameAndTypeConstantInfo.TAG:
                return new NameAndTypeConstantInfo();
            case MethodHandleConstantInfo.TAG:
                return new MethodHandleConstantInfo();
            case MethodTypeConstantInfo.TAG:
                return new MethodTypeConstantInfo();
            case ModuleConstantInfo.TAG:
                return new ModuleConstantInfo();
            case PackageConstantInfo.TAG:
                return new PackageConstantInfo();
            case DynamicConstantInfo.TAG:
                return new DynamicConstantInfo();
            case InvokeDynamicConstantInfo.TAG:
                return new InvokeDynamicConstantInfo();
            default:
                throw new ClassFormatError("tag = " + tag);
        }
    }

    @Override
    public void read(@NotNull LimitedDataInput in) throws IOException {
        final int occupiedSize = in.readUnsignedShort();
        if (occupiedSize == 0) {
            throw new RuntimeException();
        }
        list.clear();
        list.add(new ConstantSlot());
        map.clear();
        for (int index = 1; index < occupiedSize; index++) {
            ConstantInfo info = createByTag(in.readUnsignedByte());
            assert index == list.size();
            info.newIndex = index;
            info.read(in);
            list.add(info);
            map.putIfAbsent(info, index);
            if (info instanceof Large) {
                list.add(new ConstantSlot());
                index++;
            }
        }
    }

    @Override
    public void read(@NotNull ByteBuffer buffer) {
        final int occupiedSize = 0xffff & buffer.getShort();
        if (occupiedSize == 0) {
            throw new RuntimeException();
        }
        list.clear();
        list.add(new ConstantSlot());
        map.clear();
        for (int index = 1; index < occupiedSize; index++) {
            ConstantInfo info = createByTag(0xff & buffer.get());
            assert index == list.size();
            info.newIndex = index;
            info.read(buffer);
            list.add(info);
            map.putIfAbsent(info, index);
            if (info instanceof Large) {
                list.add(new ConstantSlot());
                index++;
            }
        }
    }

    @Override
    public void write(@NotNull DataOutput out) throws IOException {
        out.writeShort(occupiedSize());
        for (ConstantInfo info : list) {
            int tag = info.tag();
            if (tag != 0) {
                out.writeByte(tag);
                info.write(out);
            }
        }
    }

    @Override
    public void write(@NotNull ByteBuffer buffer) {
        buffer.putShort((short) occupiedSize());
        for (ConstantInfo info : list) {
            int tag = info.tag();
            if (tag != 0) {
                buffer.put((byte) tag);
                info.write(buffer);
            }
        }
    }

    @NotNull
    @Override
    public String toString(@NotNull ClassFile context) {
        return "ConstantPool " + occupiedSize() + " / " + usableSize();
    }

    /**
     * Slot at zero or after long and double included
     */
    public int occupiedSize() {
        return list.size();
    }

    /**
     * Slot at zero or after long and double excluded
     */
    public int usableSize() {
        return map.size();
    }

    private int put(@NotNull ConstantInfo info) {
        Integer index = map.get(info);
        if (index != null) {
            return index;
        }
        index = list.size();
        list.add(info);
        map.put(info, index);
        return index;
    }

    public long getLong(int index) {
        return ((LongConstantInfo) list.get(index)).value;
    }

    public int putLong(long value) {
        return put(new LongConstantInfo(value));
    }

    @NotNull
    public String getUtf8(int index) {
        return ((Utf8ConstantInfo) list.get(0xffff & index)).string;
    }

    public int putUtf8(@NotNull String string) {
        return put(new Utf8ConstantInfo(string));
    }

    @NotNull
    public String getClassName(int index) {
        return getUtf8(((ClassConstantInfo) list.get(0xffff & index)).utf8Index);
    }

    public int putClassName(@NotNull String className) {
        return put(new ClassConstantInfo(putUtf8(className)));
    }

    @NotNull
    public String getSourceClassName(int index) {
        return getClassName(index).replace('/', '.');
    }

    @NotNull
    public String getPackageName(int index) {
        return getUtf8(((PackageConstantInfo) list.get(0xffff & index)).utf8Index);
    }

    @NotNull
    public String getSourcePackageName(int index) {
        return getPackageName(index).replace('/', '.');
    }

    @NotNull
    public String getModuleName(int index) {
        return getUtf8(((ModuleConstantInfo) list.get(0xffff & index)).utf8Index);
    }

    @NotNull
    public String constantValueToString(@NotNull ClassFile context, int index) {
        return list.get(0xffff & index).constantValueToString(context);
    }

    @NotNull
    public String getToString(@NotNull ClassFile context, int index) {
        return list.get(0xffff & index).toString(context);
    }

    public void getAndRetain(@NotNull ClassFile context, int index) {
        list.get(0xffff & index).retain(context);
    }

    public void writeReference(@NotNull ClassFile context, @NotNull IndentWriter writer) throws IOException {
        for (ConstantInfo info : list) {
            info.referenceCount = 0;
        }
        context.remapConstant(index -> {
            getAndRetain(context, index);
            return index;
        });
        for (ConstantInfo info : list) {
            writer.write(info.toString(context));
            writer.write(" (" + info.referenceCount + ")");
            writer.newLine();
        }
    }

    void sort(@NotNull ConstantOrder order) {
        if (order == ConstantOrder.HASH_SHUFFLE) {
            int index = 1;
            for (ConstantInfo info : map.keySet()) {
                info.newIndex = index;
                if (info instanceof Large) {
                    index += 2;
                } else {
                    index++;
                }
            }
            return;
        }
        final ConstantInfo[] newArray = new ConstantInfo[map.size()];
        {
            int index = 0;
            for (ConstantInfo info : map.keySet()) {
                newArray[index++] = info;
            }
        }
        if (order == ConstantOrder.RANDOM_SHUFFLE) {
            (new RandomContext()).shuffleArray(newArray);
        } else {
            Arrays.sort(newArray, order);
        }
        {
            int index = 1;
            for (ConstantInfo info : newArray) {
                info.newIndex = index;
                if (info instanceof Large) {
                    index += 2;
                } else {
                    index++;
                }
            }
        }
    }

    @Override
    public void remapConstant(@NotNull IntUnaryOperator remap) {
        for (ConstantInfo info : list) {
            info.remapConstant(remap);
        }
    }

    @Override
    public int applyAsInt(int oldIndex) {
        return list.get(oldIndex).newIndex; // maps old index to new index
    }

    void finishRemap() {
        for (ConstantInfo info : map.keySet()) {
            list.set(info.newIndex, info);
            if (info instanceof Large) {
                list.set(info.newIndex + 1, new ConstantSlot());
            }
        }
    }
}
