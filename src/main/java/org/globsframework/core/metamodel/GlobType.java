package org.globsframework.core.metamodel;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.FieldVisitor;
import org.globsframework.core.metamodel.fields.FieldVisitorWithContext;
import org.globsframework.core.metamodel.impl.DefaultValuesFieldVisitor;
import org.globsframework.core.metamodel.index.Index;
import org.globsframework.core.model.GlobFactory;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.MutableGlob;
import org.globsframework.core.model.globaccessor.get.GlobGetAccessor;
import org.globsframework.core.model.globaccessor.set.GlobSetAccessor;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * The schema of a family of {@link org.globsframework.core.model.Glob}s: a name, an ordered list of typed
 * {@link Field}s, the key fields among them, and annotations.
 * <p>
 * A type is built once, with {@link GlobTypeBuilderFactory}, and is immutable afterwards. It is what
 * generic code walks instead of using reflection:
 * <pre>{@code
 * for (Field field : glob.getType().getFields()) {
 *     if (glob.isSet(field)) {
 *         Object value = glob.getValue(field);
 *         ...
 *     }
 * }
 * }</pre>
 * Instances are created with {@link #instantiate()}.
 * <p>
 * Executed examples (cookbook): <a href="https://raw.githubusercontent.com/globsframework/globsframework/main/doc/cookbook.md">globsframework/doc/cookbook.md</a>
 * on GitHub — also bundled in this jar and in its {@code -sources.jar} under {@code META-INF/globs/cookbook.md}.
 */
public interface GlobType extends Annotations {

    String getName();

    /**
     * @return the field with that name
     * @throws ItemNotFound if the type has no such field; use {@link #findField(String)} to get null instead
     */
    Field getField(String name) throws ItemNotFound;

    <T extends Field> T getTypedField(String name) throws ItemNotFound;

    /**
     * @return the field with that name, or null if the type has none
     */
    Field findField(String name);

    default Optional<Field> findOptField(String name) {
        return Optional.ofNullable(findField(name));
    }

    boolean hasField(String name);

    /**
     * @return the fields in declaration order: {@code getFields()[i].getIndex() == i}. Do not modify the array.
     */
    Field[] getFields();

    Stream<Field> streamFields();

    Field getField(int index);

    int getFieldCount();

    /**
     * @return the key fields (those declared with a {@code KeyField} annotation), in key order; empty if the
     *         type has no key
     */
    Field[] getKeyFields();

    Field findFieldWithAnnotation(Key key);

    Field getFieldWithAnnotation(Key key) throws ItemNotFound;

    Collection<Field> getFieldsWithAnnotation(Key key);

    Collection<Index> getIndices();

    GlobFactory getGlobFactory();

    <T> T getRegistered(Class<T> klass);

    <T> T getRegistered(Class<T> klass, T NULL);

    String describe();

    default <T extends GlobGetAccessor> T getGetAccessor(Field field) {
        return (T) getGlobFactory().getGetValueAccessor(field);
    }

    default <T extends GlobSetAccessor> T getSetAccessor(Field field) { // write code in factory
        return (T) getGlobFactory().getSetValueAccessor(field);
    }

    /**
     * @return a new, empty Glob of this type: every field is unset (see
     *         {@link org.globsframework.core.model.FieldValuesAccessor#isSet(Field)})
     */
    default MutableGlob instantiate() {
        return instantiate(null);
    }

    default MutableGlob instantiate(Object context) {
        return getGlobFactory().create(context);
    }

    default MutableGlob instantiateWithDefaults() {
        return instantiateWithDefaults(null);
    }

    default MutableGlob instantiateWithDefaults(Object context) {
        MutableGlob glob = instantiate(context);
        FieldVisitorWithContext<MutableGlob> visitor = DefaultValuesFieldVisitor.INSTANCE;
        streamFields().forEach(field -> field.safeAccept(visitor, glob));
        return glob;
    }

    default <T extends FieldVisitor> T accept(T visitor) throws Exception {
        return getGlobFactory().accept(visitor);
    }

    default <T extends FieldVisitor> T saveAccept(T visitor) {
        try {
            return getGlobFactory().accept(visitor);
        } catch (Exception e) {
            throw new RuntimeException("for visitor : " + visitor.getClass().getName(), e);
        }
    }

    default boolean hasKeys() {
        return getKeyFields().length != 0;
    }

    Comparator<Key> sameKeyComparator();

    // use with caution: call to next should always initialize a static final field to prevent to big value
    // it allocate an array in the implementation
    // Caution if calling constructor with an index to not use the index of others.
    // we do not passe the build to the Property to allow the build to not be static
    // even if the property is static.
    // but it mean the build is as if a static
     record Property<T>(int index) {
         private final static AtomicInteger count = new AtomicInteger();

         public Property() {
             this(next());
         }

         public static int next() {
             return count.incrementAndGet();
         }
    }

    interface Build<T> {
        T create(GlobType globType);
    }

    <T> T get(Property<T> property, Build<T> build);

    <T> void unset(Property<T> property);

    <T> void init(Property<T> property, T value);
}
