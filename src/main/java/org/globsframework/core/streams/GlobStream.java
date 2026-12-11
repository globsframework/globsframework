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

    /**
     * The fields this stream has a column for: for a SQL query, the fields of the root type that were selected
     * ({@code select(field)}, {@code selectAll()}).
     */
    Collection<Field> getFields();

    /**
     * The accessor of {@code field}'s column. Get it once, before the loop, and read it at each row.
     * <p>
     * In globs-sql the implementation returns {@code null} for a field that was not selected, and the columns
     * of a joined table are not here at all: take their accessor from the builder
     * ({@code retrieveUnTyped(tableRef.column(field))}, or the typed {@code retrieve(field)}) before running
     * the query. Cast to the typed sub-interface ({@code StringAccessor}...) to read without boxing.
     *
     * @return the accessor, or {@code null} if the stream has no column for that field
     */
    Accessor getAccessor(Field field);

    /**
     * Releases what the stream holds (a JDBC {@code ResultSet} and statement). A SQL query built with
     * {@code getQuery()} also closes it by itself once the last row is read; one from
     * {@code getNotAutoCloseQuery()} does not.
     */
    void close();
}
