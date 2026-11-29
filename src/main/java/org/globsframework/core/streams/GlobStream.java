package org.globsframework.core.streams;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.streams.accessors.Accessor;

import java.io.Closeable;
import java.util.Collection;

/**
 * A cursor over rows of values, such as the result of a SQL query ({@code SelectQuery.execute()}).
 * <p>
 * Ask for the accessors first, then iterate: each {@link #next()} moves every accessor to the next row.
 * <pre>{@code
 * GlobStream stream = query.execute();
 * Accessor name = stream.getAccessor(Customer.NAME);
 * while (stream.next()) {
 *     Object value = name.getObjectValue();
 * }
 * }</pre>
 * Close it when done, unless whatever created it does.
 */
public interface GlobStream extends Closeable {

    /**
     * Moves to the next row.
     *
     * @return false when there are no more rows
     */
    boolean next();

    Collection<Field> getFields();

    Accessor getAccessor(Field field);

    void close();
}
