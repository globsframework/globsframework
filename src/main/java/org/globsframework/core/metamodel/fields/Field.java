package org.globsframework.core.metamodel.fields;

import org.globsframework.core.metamodel.Annotations;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.type.DataType;
import org.globsframework.core.model.FieldValuesAccessor;
import org.globsframework.core.utils.exceptions.InvalidParameter;

/**
 * A field of a {@link GlobType}, and the key used to read or write that field on a
 * {@link org.globsframework.core.model.Glob}.
 * <p>
 * {@code Field} is sealed: generic code can switch over the kinds exhaustively instead of using
 * reflection.
 * <pre>{@code
 * Object converted = switch (field) {
 *     case GlobField<?> f -> toMap((Glob) value);
 *     case GlobArrayField<?> f -> Arrays.stream((Glob[]) value).map(this::toMap).toList();
 *     case IntegerArrayField f -> Arrays.stream((int[]) value).boxed().toList();
 *     case StringArrayField f -> List.of((String[]) value);
 *     default -> value;
 * };
 * }</pre>
 * The kinds, with the Java class of their value ({@link #getValueClass()}):
 * <table>
 * <caption>Field kinds</caption>
 * <tr><th>single value</th><th>value</th><th>array</th><th>value</th></tr>
 * <tr><td>{@link BooleanField}</td><td>{@code Boolean}</td><td>{@link BooleanArrayField}</td><td>{@code boolean[]}</td></tr>
 * <tr><td>{@link IntegerField}</td><td>{@code Integer}</td><td>{@link IntegerArrayField}</td><td>{@code int[]}</td></tr>
 * <tr><td>{@link LongField}</td><td>{@code Long}</td><td>{@link LongArrayField}</td><td>{@code long[]}</td></tr>
 * <tr><td>{@link DoubleField}</td><td>{@code Double}</td><td>{@link DoubleArrayField}</td><td>{@code double[]}</td></tr>
 * <tr><td>{@link StringField}</td><td>{@code String}</td><td>{@link StringArrayField}</td><td>{@code String[]}</td></tr>
 * <tr><td>{@link BigDecimalField}</td><td>{@code BigDecimal}</td><td>{@link BigDecimalArrayField}</td><td>{@code BigDecimal[]}</td></tr>
 * <tr><td>{@link GlobField}</td><td>{@code Glob} of one type</td><td>{@link GlobArrayField}</td><td>{@code Glob[]}</td></tr>
 * <tr><td>{@link GlobUnionField}</td><td>{@code Glob} of one of several types</td><td>{@link GlobArrayUnionField}</td><td>{@code Glob[]}</td></tr>
 * <tr><td>{@link DateField}</td><td>{@code LocalDate}</td><td colspan="2" rowspan="3">no array form</td></tr>
 * <tr><td>{@link DateTimeField}</td><td>{@code ZonedDateTime}</td></tr>
 * <tr><td>{@link BytesField}</td><td>{@code byte[]}</td></tr>
 * </table>
 * Visitors are the other way to dispatch on the kind: {@link #safeAccept(FieldVisitor)} over the
 * metamodel, and {@code glob.safeAccept(FieldValueVisitor)} over the set values of a Glob.
 * <p>
 * A field belongs to exactly one type ({@link #getGlobType()}); using it on a Glob of another type throws
 * {@code InvalidParameter}. A field carries annotations ({@link Annotations#hasAnnotation}).
 * <p>
 * There is no {@code field.value(x)}: a {@code (field, value)} pair is a
 * {@link org.globsframework.core.model.FieldValue}.
 */
public sealed interface Field extends Annotations
        permits BooleanField, IntegerField, LongField, StringField, DoubleField, BytesField, BigDecimalField, DateField, DateTimeField, GlobField, GlobUnionField,
        BooleanArrayField, IntegerArrayField, LongArrayField, StringArrayField, DoubleArrayField, BigDecimalArrayField, GlobArrayField, GlobArrayUnionField {

    /**
     * @return the name given at declaration; it is also the name used by the JSON, SQL, ... serializers
     */
    String getName();

    String getFullName();

    GlobType getGlobType();

    boolean checkValue(Object object) throws InvalidParameter;

    Class getValueClass();

    boolean isKeyField();

    Object getDefaultValue();

    boolean isRequired();

    <T extends FieldVisitor> T accept(T visitor) throws Exception;

    <T extends FieldVisitor> T safeAccept(T visitor);

    <T extends FieldVisitorWithContext<C>, C> T accept(T visitor, C context) throws Exception;

    <T extends FieldVisitorWithContext<C>, C> T safeAccept(T visitor, C context);

    <T extends FieldVisitorWithTwoContext<C, D>, C, D> T accept(T visitor, C ctx1, D ctx2) throws Exception;

    <T extends FieldVisitorWithTwoContext<C, D>, C, D> T safeAccept(T visitor, C ctx1, D ctx2);

    <T extends FieldValueVisitor> T acceptValue(T visitor, Object value) throws Exception;

    <T extends FieldValueVisitor> T safeAcceptValue(T visitor, Object value);

    <T extends FieldValueVisitorWithContext<Context>, Context> T acceptValue(T visitor, Object value, Context context) throws Exception;

    <T extends FieldValueVisitorWithContext<Context>, Context> T safeAcceptValue(T visitor, Object value, Context context);

    default <T extends FieldValueVisitorWithContext<Context>, Context> T safeAcceptValue(T visitor, FieldValuesAccessor value, Context context) {
        return safeAcceptValue(visitor, value.getValue(this), context);
    }

    DataType getDataType();

    /**
     * Returns the index of the field within the containing GlobType. The order of fields
     * within a GlobType is that of the declaration. This method is mainly used for optimization purposes.
     */
    int getIndex();

    int getKeyIndex();

    boolean valueEqual(Object o1, Object o2);

    /*
    On Glob compare keys if the Glob has keys else compare all values.
     */
    boolean valueOrKeyEqual(Object o1, Object o2);

    int valueHash(Object o1);

    Object normalize(Object value);

    <T> T getRegistered(Class<T> klass);

    default StringField asStringField() {
        if (!(this instanceof StringField)) {
            throw new RuntimeException(getFullName() + " is not a StringField but a " + getDataType());
        }
        return (StringField) this;
    }

    default IntegerField asIntegerField() {
        if (!(this instanceof IntegerField)) {
            throw new RuntimeException(getFullName() + " is not a IntegerField but a " + getDataType());
        }
        return (IntegerField) this;
    }

    default BooleanField asBooleanField() {
        if (!(this instanceof BooleanField)) {
            throw new RuntimeException(getFullName() + " is not a BooleanField but a " + getDataType());
        }
        return (BooleanField) this;
    }

    default DoubleField asDoubleField() {
        if (!(this instanceof DoubleField)) {
            throw new RuntimeException(getFullName() + " is not a DoubleField but a " + getDataType());
        }
        return (DoubleField) this;
    }

    default LongField asLongField() {
        if (!(this instanceof LongField)) {
            throw new RuntimeException(getFullName() + " is not a LongField but a " + getDataType());
        }
        return (LongField) this;
    }

    default BigDecimalField asBigDecimalField() {
        if (!(this instanceof BigDecimalField)) {
            throw new RuntimeException(getFullName() + " is not a BigDecimalField but a " + getDataType());
        }
        return (BigDecimalField) this;
    }

    default DateField asDateField() {
        if (!(this instanceof DateField)) {
            throw new RuntimeException(getFullName() + " is not a DateField but a " + getDataType());
        }
        return (DateField) this;
    }

    default DateTimeField asDateTimeField() {
        if (!(this instanceof DateTimeField)) {
            throw new RuntimeException(getFullName() + " is not a DateTimeField but a " + getDataType());
        }
        return (DateTimeField) this;
    }

    default GlobArrayField<?> asGlobArrayField() {
        if (!(this instanceof GlobArrayField)) {
            throw new RuntimeException(getFullName() + " is not a GlobArrayField but a " + getDataType());
        }
        return (GlobArrayField<?>) this;
    }

    default GlobField<?> asGlobField() {
        if (!(this instanceof GlobField)) {
            throw new RuntimeException(getFullName() + " is not a GlobField but a " + getDataType());
        }
        return (GlobField<?>) this;
    }

    default GlobArrayUnionField asGlobArrayUnionField() {
        if (!(this instanceof GlobArrayUnionField)) {
            throw new RuntimeException(getFullName() + " is not a GlobArrayUnionField but a " + getDataType());
        }
        return (GlobArrayUnionField) this;
    }

    default GlobUnionField asGlobUnionField() {
        if (!(this instanceof GlobUnionField)) {
            throw new RuntimeException(getFullName() + " is not a GlobUnionField but a " + getDataType());
        }
        return (GlobUnionField) this;
    }

    default StringArrayField asStringArrayField() {
        if (!(this instanceof StringArrayField)) {
            throw new RuntimeException(getFullName() + " is not a StringArrayField but a " + getDataType());
        }
        return (StringArrayField) this;
    }

    default BooleanArrayField asBooleanArrayField() {
        if (!(this instanceof BooleanArrayField)) {
            throw new RuntimeException(getFullName() + " is not a BooleanArrayField but a " + getDataType());
        }
        return (BooleanArrayField) this;
    }

    default IntegerArrayField asIntegerArrayField() {
        if (!(this instanceof IntegerArrayField)) {
            throw new RuntimeException(getFullName() + " is not a IntegerArrayField but a " + getDataType());
        }
        return (IntegerArrayField) this;
    }

    default LongArrayField asLongArrayField() {
        if (!(this instanceof LongArrayField)) {
            throw new RuntimeException(getFullName() + " is not a LongArrayField but a " + getDataType());
        }
        return (LongArrayField) this;
    }

    default DoubleArrayField asDoubleArrayField() {
        if (!(this instanceof DoubleArrayField)) {
            throw new RuntimeException(getFullName() + " is not a DoubleArrayField but a " + getDataType());
        }
        return (DoubleArrayField) this;
    }

    default BigDecimalArrayField asBigDecimalArrayField() {
        if (!(this instanceof BigDecimalArrayField)) {
            throw new RuntimeException(getFullName() + " is not a BigDecimalArrayField but a " + getDataType());
        }
        return (BigDecimalArrayField) this;
    }

    void toString(StringBuilder buffer, Object value);
}
