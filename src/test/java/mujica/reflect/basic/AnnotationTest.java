package mujica.reflect.basic;

import mujica.reflect.modifier.CodeHistory;
import org.junit.Assert;
import org.junit.Test;

import java.lang.annotation.*;
import java.util.Arrays;
import java.util.Comparator;

@CodeHistory(date = "2022/10/19", project = "nettyon", name = "AnnotationInheritanceRepetitionTest")
@CodeHistory(date = "2026/4/10")
public class AnnotationTest {

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @interface Mark {

        int data();
    }

    @Mark(data = 1)
    static class Marked {

        @Mark(data = 2)
        public void foo() {}

        @Mark(data = 3)
        public void bar() {}
    }

    static class MarkedChild extends Marked {

        @Override
        public void foo() {}
    }

    @Test
    public void caseMarked() throws ReflectiveOperationException {
        Mark mark;
        mark = Marked.class.getAnnotation(Mark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(1, mark.data());
        mark = MarkedChild.class.getAnnotation(Mark.class);
        Assert.assertNull(mark);
        mark = Marked.class.getDeclaredMethod("foo").getAnnotation(Mark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(2, mark.data());
        mark = MarkedChild.class.getDeclaredMethod("foo").getAnnotation(Mark.class);
        Assert.assertNull(mark);
        mark = MarkedChild.class.getMethod("bar").getAnnotation(Mark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(3, mark.data());
    }

    @Test
    public void caseMarkedArray() throws ReflectiveOperationException {
        Mark[] marks;
        marks = Marked.class.getAnnotationsByType(Mark.class);
        Assert.assertEquals(1, marks.length);
        Assert.assertEquals(1, marks[0].data());
        marks = MarkedChild.class.getAnnotationsByType(Mark.class);
        Assert.assertEquals(0, marks.length);
        marks = Marked.class.getDeclaredMethod("foo").getAnnotationsByType(Mark.class);
        Assert.assertEquals(1, marks.length);
        Assert.assertEquals(2, marks[0].data());
        marks = MarkedChild.class.getDeclaredMethod("foo").getAnnotationsByType(Mark.class);
        Assert.assertEquals(0, marks.length);
        marks = MarkedChild.class.getMethod("bar").getAnnotationsByType(Mark.class);
        Assert.assertEquals(1, marks.length);
        Assert.assertEquals(3, marks[0].data());
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @interface InheritedMark {

        int data();
    }

    @InheritedMark(data = 11)
    static class InheritedMarked {

        @InheritedMark(data = 12)
        public void back() {}

        @InheritedMark(data = 13)
        public void sign() {}
    }

    static class InheritedMarkedChild extends InheritedMarked {

        @Override
        public void back() {}

        @InheritedMark(data = 14)
        @Override
        public void sign() {}
    }

    @Test
    public void caseInheritedMarked() throws ReflectiveOperationException {
        InheritedMark mark;
        mark = InheritedMarked.class.getAnnotation(InheritedMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(11, mark.data());
        mark = InheritedMarkedChild.class.getAnnotation(InheritedMark.class);
        Assert.assertNotNull(mark); // @Inherited works here
        Assert.assertEquals(11, mark.data());
        mark = InheritedMarked.class.getDeclaredMethod("back").getAnnotation(InheritedMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(12, mark.data());
        mark = InheritedMarkedChild.class.getDeclaredMethod("back").getAnnotation(InheritedMark.class);
        Assert.assertNull(mark); // @Inherited only works on class
        mark = InheritedMarked.class.getDeclaredMethod("sign").getAnnotation(InheritedMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(13, mark.data());
        mark = InheritedMarkedChild.class.getDeclaredMethod("sign").getAnnotation(InheritedMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(14, mark.data());
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Repeatable(RepeatedMark.class)
    @interface RepeatingMark {

        int data();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @interface RepeatedMark {

        RepeatingMark[] value() default {};

        int extra() default -1;
    }

    @RepeatingMark(data = 21)
    @RepeatingMark(data = 22)
    static class RepeatedMarked {

        @RepeatingMark(data = 23)
        public void vital() {}

        public void green() {}
    }

    @RepeatingMark(data = 24)
    static class RepeatedMarkedChild extends RepeatedMarked {

        @RepeatingMark(data = 25)
        @Override
        public void green() {}
    }

    @Test
    public void caseRepeatingMarked() throws ReflectiveOperationException {
        RepeatingMark mark;
        mark = RepeatedMarked.class.getAnnotation(RepeatingMark.class);
        Assert.assertNull(mark);
        mark = RepeatedMarkedChild.class.getAnnotation(RepeatingMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(24, mark.data());
        mark = RepeatedMarked.class.getDeclaredMethod("vital").getAnnotation(RepeatingMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(23, mark.data());
        mark = RepeatedMarked.class.getDeclaredMethod("green").getAnnotation(RepeatingMark.class);
        Assert.assertNull(mark);
        mark = RepeatedMarkedChild.class.getDeclaredMethod("green").getAnnotation(RepeatingMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(25, mark.data());
    }

    @Test
    public void caseRepeatedMarked() throws ReflectiveOperationException {
        RepeatedMark mark;
        RepeatingMark[] arrayValue;
        mark = RepeatedMarked.class.getAnnotation(RepeatedMark.class);
        Assert.assertNotNull(mark);
        Assert.assertEquals(-1, mark.extra());
        arrayValue = mark.value();
        Assert.assertEquals(2, arrayValue.length);
        Arrays.sort(arrayValue, Comparator.comparingInt(RepeatingMark::data));
        Assert.assertEquals(21, arrayValue[0].data());
        Assert.assertEquals(22, arrayValue[1].data());
        mark = RepeatedMarkedChild.class.getAnnotation(RepeatedMark.class);
        Assert.assertNull(mark);
        mark = RepeatedMarked.class.getDeclaredMethod("vital").getAnnotation(RepeatedMark.class);
        Assert.assertNull(mark);
        mark = RepeatedMarked.class.getDeclaredMethod("green").getAnnotation(RepeatedMark.class);
        Assert.assertNull(mark);
        mark = RepeatedMarkedChild.class.getDeclaredMethod("green").getAnnotation(RepeatedMark.class);
        Assert.assertNull(mark);
    }

    @Test
    public void caseRepeatedMarkedArray() throws ReflectiveOperationException {
        RepeatingMark[] marks;
        marks = RepeatedMarked.class.getAnnotationsByType(RepeatingMark.class);
        Assert.assertEquals(2, marks.length);
        Arrays.sort(marks, Comparator.comparingInt(RepeatingMark::data));
        Assert.assertEquals(21, marks[0].data());
        Assert.assertEquals(22, marks[1].data());
        marks = RepeatedMarkedChild.class.getAnnotationsByType(RepeatingMark.class);
        Assert.assertEquals(1, marks.length);
        Assert.assertEquals(24, marks[0].data());
        marks = RepeatedMarked.class.getDeclaredMethod("vital").getAnnotationsByType(RepeatingMark.class);
        Assert.assertEquals(1, marks.length);
        Assert.assertEquals(23, marks[0].data());
        marks = RepeatedMarked.class.getDeclaredMethod("green").getAnnotationsByType(RepeatingMark.class);
        Assert.assertEquals(0, marks.length);
        marks = RepeatedMarkedChild.class.getDeclaredMethod("green").getAnnotationsByType(RepeatingMark.class);
        Assert.assertEquals(1, marks.length);
        Assert.assertEquals(25, marks[0].data());
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @Repeatable(RepeatedInheritedMark.class)
    @interface RepeatingInheritedMark {

        int data();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @interface RepeatedInheritedMark {

        RepeatingInheritedMark[] value() default {};
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @Repeatable(RepeatedItemInheritedMark.class)
    @interface RepeatingItemInheritedMark {

        int data();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @interface RepeatedItemInheritedMark {

        RepeatingItemInheritedMark[] value() default {};
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @Repeatable(RepeatedListInheritedMark.class)
    @interface RepeatingListInheritedMark {

        int data();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Inherited
    @interface RepeatedListInheritedMark {

        RepeatingListInheritedMark[] value() default {};
    }
}
