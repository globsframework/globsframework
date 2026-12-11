package org.globsframework.core.metamodel.fields;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.FieldValuesAccessor;
import org.globsframework.core.model.Glob;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * A field holding one Glob whose type is one of a fixed list: a tagged union, the "one of" of JSON schema or
 * protobuf. There is no separate tag: the kind of the value <em>is</em> the type of the Glob.
 * <pre>{@code
 * @SuppressWarnings("unchecked")
 * Supplier<GlobType>[] kinds = new Supplier[]{() -> Circle.TYPE, () -> Rect.TYPE};
 * MAIN = builder.declareGlobUnionField("main", kinds);
 *
 * drawing.set(MAIN, Rect.TYPE.instantiate().set(Rect.WIDTH, 3.0));
 * Glob main = drawing.get(MAIN);
 * if (main.getType() == Rect.TYPE) { ... }
 * }</pre>
 * Setting a Glob of a type that is not in the list throws {@code InvalidParameter} (unless value checks are
 * turned off with {@code -Dglobsframework.field.no.check=true}).
 * <p>
 * Serializers write the type name next to the value; in JSON (globs-gson) a union is an object with a single
 * property named after the value's type: {@code "main": {"Rect": {"width": 3.0}}}.
 * <p>
 * For several values, each of one of the types, see {@link GlobArrayUnionField}.
 */
public non-sealed interface GlobUnionField extends Field, Function<FieldValuesAccessor, Glob> {
    /**
     * The allowed types, in declaration order. The suppliers given to the builder are called on first use,
     * so a union may name a type that is declared later, or the enclosing type itself.
     */
    Collection<GlobType> getTargetTypes();

    /**
     * Whether {@code type} is one of the allowed types: the same instance, not only the same name. A type
     * rebuilt from JSON ({@code GSonUtils.decodeGlobType}) is not valid for a field of the original type.
     */
    boolean isValidType(GlobType type);

    /**
     * The allowed type with that name, which is how a reader (JSON, binary) maps the type name it reads to a
     * type.
     *
     * @throws RuntimeException if no allowed type has that name; the message lists the allowed names
     */
    GlobType getTargetType(String name);

    /**
     * {@code glob.get(this)}, so the field can be used as a {@code Function}: {@code globs.stream().map(MAIN)}.
     */
    default Glob apply(FieldValuesAccessor glob) {
        return glob.get(this);
    }

}
