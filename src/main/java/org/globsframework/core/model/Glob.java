package org.globsframework.core.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.Link;

/**
 * A record of a {@link GlobType}: one value per field, read with typed accessors.
 * <pre>{@code
 * String name = person.get(Person.NAME);          // typed read
 * int id = person.get(Person.ID, 0);              // with a default when null or unset
 * Object raw = person.getValue(field);            // untyped read, for generic code
 * }</pre>
 * Each field is either <em>unset</em>, or <em>set</em> to a value that may be null; {@link #isSet(Field)}
 * tells them apart and an unset field reads as null. Serializers rely on it: unset fields are not written,
 * and fields missing from the input stay unset.
 * <p>
 * {@code Glob} is the read-only view; the instances created by {@link GlobType#instantiate()} are
 * {@link MutableGlob}s. Treat a Glob held by someone else (a repository, a cache) as read-only.
 */
public interface Glob extends FieldValues {
    GlobType getType();

    /**
     * @return the key built from the values of the key fields ({@link GlobType#getKeyFields()})
     */
    Key getKey();

    Key getTargetKey(Link link);

    boolean matches(FieldValues values);

    boolean matches(FieldValue... values);

    FieldValues getValues();

    /**
     * @return a deep copy: same set and unset fields, arrays copied, nested Globs duplicated in turn. The
     *         original is not modified by changes to the copy, nor the copy by changes to the original.
     */
    MutableGlob duplicate();

    default Key getNewKey() {
        return KeyBuilder.createFromValues(getType(), this);
    }

    default boolean same(Glob glob) {
        if (glob == this) {
            return true;
        }
        if (glob == null) {
            return false;
        }
        for (Field field : getType().getFields()) {
            if (!field.valueEqual(getValue(field), glob.getValue(field))) {
                return false;
            }
        }
        return true;
    }
}
