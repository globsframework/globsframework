package org.globsframework.core.streams.accessors;

/**
 * A value read on demand: the accessor is kept, and asked for its value each time it is needed.
 * <p>
 * It plays two roles:
 * <ul>
 * <li><b>output</b>: one column of the current row of a {@link org.globsframework.core.streams.GlobStream}
 *     (a SQL query result); the value changes each time the stream moves;</li>
 * <li><b>input</b>: a parameter read when a request runs. A SQL constraint ({@code Constraints.equal(field,
 *     accessor)}) or a create/update builder ({@code set(field, accessor)}) given an accessor reads it at each
 *     execution, so one prepared request is rerun with new values without being rebuilt. The
 *     {@code utils.Value*Accessor} classes ({@code ValueIntegerAccessor}, {@code ValueStringAccessor}...) are
 *     holders for that: {@code setValue(...)}, then run the request again.</li>
 * </ul>
 * Typed sub-interfaces ({@code IntegerAccessor}, {@code StringAccessor}, ...) read without boxing.
 * The numeric ones add a primitive getter taking the value to use for null ({@code getValue(0)}).
 */
public interface Accessor {
    /**
     * The current value, boxed; {@code null} for SQL {@code NULL} or an unset holder.
     */
    Object getObjectValue();
}
