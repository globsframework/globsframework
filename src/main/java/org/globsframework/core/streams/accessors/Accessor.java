package org.globsframework.core.streams.accessors;

/**
 * Reads one column of the current row of a {@link org.globsframework.core.streams.GlobStream}; the value
 * changes each time the stream moves. Typed sub-interfaces ({@code StringAccessor}, ...) avoid the boxing.
 */
public interface Accessor {
    Object getObjectValue();
}
