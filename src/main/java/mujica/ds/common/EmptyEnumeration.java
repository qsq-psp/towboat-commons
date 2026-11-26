package mujica.ds.common;

import java.util.Enumeration;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Created on 2026/11/21.
 */
public class EmptyEnumeration<E> implements Enumeration<E> {

    public static final Enumeration<Object> INSTANCE = new EmptyEnumeration<>();

    @Override
    public boolean hasMoreElements() {
        return false;
    }

    @Override
    public E nextElement() {
        throw new NoSuchElementException();
    }

    @SuppressWarnings("unchecked")
    @Override
    public Iterator<E> asIterator() {
        return (Iterator<E>) EmptyIterator.INSTANCE;
    }
}
