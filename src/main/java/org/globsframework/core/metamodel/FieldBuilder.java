package org.globsframework.core.metamodel;

import org.globsframework.core.metamodel.fields.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Supplier;

/**
 * A field being declared, for what does not fit in its annotations: the objects registered on it
 * ({@link Field#getRegistered}). They are handed to the field when it is built and cannot change afterwards.
 * <p>
 * Obtained from {@link GlobTypeBuilder#buildField}, and ended by exactly one {@code asXxxField}, which declares
 * the field on the type builder and returns it, as the matching {@code declareXxxField} would.
 */
public interface FieldBuilder {

    <T> FieldBuilder register(Class<T> klass, T instance);

    StringField asStringField();

    StringArrayField asStringArrayField();

    IntegerField asIntegerField();

    IntegerArrayField asIntegerArrayField();

    DoubleField asDoubleField();

    DoubleArrayField asDoubleArrayField();

    LongField asLongField();

    LongArrayField asLongArrayField();

    BigDecimalField asBigDecimalField();

    BigDecimalArrayField asBigDecimalArrayField();

    BooleanField asBooleanField();

    BooleanArrayField asBooleanArrayField();

    DateField asDateField();

    DateTimeField asDateTimeField();

    BytesField asBytesField();

    <T> GlobField<T> asGlobField(Supplier<GlobType> globType);

    <T> GlobArrayField<T> asGlobArrayField(Supplier<GlobType> globType);

    GlobUnionField asGlobUnionField(Collection<Supplier<GlobType>> types);

    GlobArrayUnionField asGlobUnionArrayField(Collection<Supplier<GlobType>> types);

    /**
     * @deprecated a {@code Supplier<GlobType>[]} can only be created raw, hence unchecked; use
     * {@link #asGlobUnionField(Collection)} with {@code List.of(...)}.
     */
    @Deprecated
    default GlobUnionField asGlobUnionField(Supplier<GlobType>[] types) {
        return asGlobUnionField(Arrays.asList(types));
    }

    /**
     * @deprecated use {@link #asGlobUnionArrayField(Collection)} with {@code List.of(...)}.
     */
    @Deprecated
    default GlobArrayUnionField asGlobUnionArrayField(Supplier<GlobType>[] types) {
        return asGlobUnionArrayField(Arrays.asList(types));
    }
}
