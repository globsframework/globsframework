package org.globsframework.core.metamodel.fields;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.FieldValuesAccessor;
import org.globsframework.core.model.Glob;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * A field holding an array of Globs, each of which may be of any of a fixed list of types: a heterogeneous
 * list. As for {@link GlobUnionField}, the kind of each element is its Glob type.
 * <pre>{@code
 * SHAPES = builder.declareGlobUnionArrayField("shapes", kinds);   // kinds: List<Supplier<GlobType>>
 *
 * drawing.set(SHAPES, new Glob[]{circle, rect});
 * for (Glob shape : drawing.getOrEmpty(SHAPES)) {
 *     if (shape.getType() == Circle.TYPE) { ... }
 * }
 * }</pre>
 * Mind the names: the builder method is {@code declareGlobUnionArrayField}, the field it returns is a
 * {@code GlobArrayUnionField}. An element of a type not in the list makes {@code set} throw
 * {@code InvalidParameter} (unless value checks are off, {@code -Dglobsframework.field.no.check=true}).
 * <p>
 * In JSON (globs-gson) each element is an object with a single property named after its type:
 * {@code "shapes": [{"Circle": {"radius": 1.0}}, {"Rect": {"width": 3.0}}]}.
 */
public non-sealed interface GlobArrayUnionField extends Field, Function<FieldValuesAccessor, Glob[]> {
    /**
     * Whether {@code type} is one of the allowed types: the same instance, not only the same name. A type
     * rebuilt from JSON ({@code GSonUtils.decodeGlobType}) is not valid for a field of the original type.
     */
    boolean isValidType(GlobType type);

    /**
     * The allowed types, in declaration order. The suppliers given to the builder are called on first use,
     * so a union may name a type that is declared later, or the enclosing type itself.
     */
    Collection<GlobType> getTargetTypes();

    /**
     * The allowed type with that name, which is how a reader (JSON, binary) maps the type name it reads to a
     * type.
     *
     * @throws RuntimeException if no allowed type has that name; the message lists the allowed names
     */
    GlobType getTargetType(String name);

    /**
     * {@code glob.get(this)}, so the field can be used as a {@code Function}.
     */
    default Glob[] apply(FieldValuesAccessor glob) {
        return glob.get(this);
    }

    /**
     * The elements as a stream; empty when the field is unset or null.
     */
    default Stream<Glob> stream(FieldValuesAccessor fieldValuesAccessor) {
        return fieldValuesAccessor.stream(this);
    }

    /**
     * Internal: adds an allowed type after construction, for code that rebuilds a type from a description
     * ({@code GlobTypeToGlob}). Not for application code.
     */
    void __add__(GlobType type);
}
