package org.globsframework.core.metamodel;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.Key;
import org.globsframework.core.utils.Ref;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Annotations of a {@link GlobType} or of a {@link org.globsframework.core.metamodel.fields.Field}.
 * <p>
 * An annotation is itself a Glob, of a type declared for that purpose, and is looked up by a {@link Key}.
 * By convention the annotation type lives in a class exposing {@code TYPE} and {@code UNIQUE_KEY} (an
 * empty key of {@code TYPE}, what lookups use); a valueless annotation also exposes {@code UNIQUE_GLOB},
 * the instance to attach:
 * <pre>{@code
 * public class Sensitive {
 *     public static final GlobType TYPE;
 *     public static final Key UNIQUE_KEY;
 *     public static final Glob UNIQUE_GLOB;
 *
 *     static {
 *         TYPE = GlobTypeBuilderFactory.create("Sensitive").build();
 *         UNIQUE_KEY = KeyBuilder.newEmptyKey(TYPE);
 *         UNIQUE_GLOB = TYPE.instantiate();
 *     }
 * }
 *
 * PASSWORD = builder.declareStringField("password", Sensitive.UNIQUE_GLOB);
 * PASSWORD.hasAnnotation(Sensitive.UNIQUE_KEY);   // true
 * }</pre>
 * An annotation carrying values declares fields on its type and offers a factory, like
 * {@link org.globsframework.core.metamodel.annotations.Comment#create(String)}; the values are read on the
 * annotation Glob ({@code field.findAnnotation(Comment.UNIQUE_KEY).get(Comment.VALUE)}).
 * <p>
 * Serializers that rebuild a type from its description (JSON, ...) need the annotation types too: see
 * {@link org.globsframework.core.metamodel.annotations.AllCoreAnnotations}.
 */
public interface Annotations {
    Stream<Glob> streamAnnotations();

    default Stream<Glob> streamAnnotations(GlobType type) {
        return streamAnnotations().filter(glob -> glob.getType().equals(type));
    }

    /**
     * @param key the {@code UNIQUE_KEY} of the annotation type
     * @return true if an annotation of that type is attached
     */
    boolean hasAnnotation(Key key);

    /**
     * @param key the {@code UNIQUE_KEY} of the annotation type
     * @return the attached annotation, or null; {@link #getAnnotation(Key)} throws instead
     */
    Glob findAnnotation(Key key);

    /**
     * @param key the {@code UNIQUE_KEY} of the annotation type
     * @return the attached annotation
     * @throws ItemNotFound if there is none
     */
    default Glob getAnnotation(Key key) {
        Glob annotation = findAnnotation(key);
        if (annotation == null) {
            throw new ItemNotFound(key.toString());
        }
        return annotation;
    }

    default <T> T getValueOrDefault(Key key, Field field, T defaultValue) {
        Glob annotation = findAnnotation(key);
        if (annotation != null) {
            return (T) annotation.getValue(field);
        }
        return defaultValue;
    }

    default Optional<Glob> findOptAnnotation(Key key) {
        return Optional.ofNullable(findAnnotation(key));
    }

    default boolean findAnnotation(Key key, Ref<Glob> result) {
        result.set(findAnnotation(key));
        return result.get() != null;
    }

}
