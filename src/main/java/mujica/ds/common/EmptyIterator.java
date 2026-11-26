package mujica.ds.common;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * Created on 2026/11/21.
 */
public class EmptyIterator<E> implements Iterator<E> {

    public static final Iterator<Object> INSTANCE = new EmptyIterator<>();

    @Override
    public boolean hasNext() {
        return false;
    }

    @Override
    public E next() {
        throw new NoSuchElementException();
    }

    @Override
    public void forEachRemaining(Consumer<? super E> action) {
        // pass
    }
}
