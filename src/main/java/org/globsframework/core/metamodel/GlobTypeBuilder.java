package org.globsframework.core.metamodel;

import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.index.MultiFieldNotUniqueIndex;
import org.globsframework.core.metamodel.index.MultiFieldUniqueIndex;
import org.globsframework.core.metamodel.index.NotUniqueIndex;
import org.globsframework.core.metamodel.index.UniqueIndex;
import org.globsframework.core.metamodel.type.DataType;
import org.globsframework.core.model.Glob;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Supplier;

/**
 * Declares the fields and annotations of a {@link GlobType}; obtained from
 * {@link GlobTypeBuilderFactory#create(String)}.
 * <p>
 * Two parallel families of methods add a field:
 * <ul>
 * <li>{@code declareXxxField(name, annotations...)} returns the typed field ({@code StringField},
 *     {@code IntegerField}, ...), to keep in a {@code static final} field of a holder class;</li>
 * <li>{@code addXxxField(name, annotations...)} returns the builder, for chaining when the type is built
 *     dynamically.</li>
 * </ul>
 * Fields keep their declaration order ({@link Field#getIndex()}). The name of a field is also its name in
 * JSON, its column name in SQL, and so on.
 * <p>
 * Annotations are Globs passed after the name, for instance {@code KeyField.ZERO} to make the field the
 * first key field, or {@code Comment.create("...")}. See {@link Annotations}.
 * <p>
 * Fields holding other Globs ({@code declareGlobField}, {@code declareGlobArrayField} and the union
 * variants) take a {@code Supplier<GlobType>}, so that two types can reference each other whatever the
 * order in which their classes are initialised.
 * <p>
 * Field kinds and the Java type of their value: {@code String}, {@code Integer}, {@code Long},
 * {@code Double}, {@code Boolean}, {@code BigDecimal}, {@code Date} ({@code LocalDate}), {@code DateTime}
 * ({@code ZonedDateTime}), {@code Bytes} ({@code byte[]}), the arrays of each scalar kind but dates and
 * bytes ({@code int[]}, {@code long[]}, {@code double[]}, {@code boolean[]}, {@code String[]},
 * {@code BigDecimal[]}), {@code Glob} ({@code Glob}), {@code GlobArray} ({@code Glob[]}), and the union
 * kinds, whose values are Globs of one of several types.
 * <p>
 * Executed examples (cookbook): <a href="https://raw.githubusercontent.com/globsframework/globsframework/main/doc/cookbook.md">globsframework/doc/cookbook.md</a>
 * on GitHub — also bundled in this jar and in its {@code -sources.jar} under {@code META-INF/globs/cookbook.md}.
 *
 * @see GlobTypeBuilderFactory
 */
public interface GlobTypeBuilder {
    /**
     * Adds an annotation to the type itself (not to a field): {@code HttpGlobResponse.UNIQUE_INSTANCE},
     * {@code DbTableName.create("T_ORDER")}... Read it with {@code type.hasAnnotation(...)}.
     */
    GlobTypeBuilder addAnnotation(Glob annotation);

    /**
     * Adds several annotations to the type; see {@link #addAnnotation(Glob)}.
     */
    GlobTypeBuilder addAnnotations(Collection<Glob> annotation);

    /**
     * Adds a {@code String} field and returns the builder, for chaining. All the {@code addXxxField} methods
     * behave the same; use them when nothing keeps the field (a type built at runtime), and read the field back
     * with {@code type.getField(name)} once the type is built. To keep the field in a constant, use the
     * {@code declareXxxField} counterpart, which returns it.
     *
     * @throws org.globsframework.core.utils.exceptions.ItemAlreadyExists if the type already has a field with
     *         that name
     */
    GlobTypeBuilder addStringField(String fieldName, Collection<Glob> annotations);

    GlobTypeBuilder addStringArrayField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addIntegerField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addIntegerArrayField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addDoubleField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addDoubleArrayField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addBigDecimalField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addBigDecimalArrayField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addDateField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addDateTimeField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addLongField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addLongArrayField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addBooleanField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addBooleanArrayField(String fieldName, Collection<Glob> globAnnotations);

    GlobTypeBuilder addBytesField(String fieldName, Collection<Glob> globAnnotations);

    /**
     * Adds a field holding one Glob of {@code type}; see {@link #declareGlobField(String, Supplier, Collection)}.
     */
    GlobTypeBuilder addGlobField(String fieldName, Collection<Glob> globAnnotations, Supplier<GlobType> type);

    GlobTypeBuilder addGlobArrayField(String fieldName, Collection<Glob> globAnnotations, Supplier<GlobType> type);

    GlobTypeBuilder addUnionGlobField(String fieldName, Collection<Glob> globAnnotations, Collection<Supplier<GlobType>> types);

    GlobTypeBuilder addUnionGlobArrayField(String fieldName, Collection<Glob> globAnnotations, Collection<Supplier<GlobType>> types);

    /**
     * @deprecated a {@code Supplier<GlobType>[]} can only be created raw, hence unchecked; use
     * {@link #addUnionGlobField(String, Collection, Collection)} with {@code List.of(...)}.
     */
    @Deprecated
    default GlobTypeBuilder addUnionGlobField(String fieldName, Collection<Glob> globAnnotations, Supplier<GlobType>[] types) {
        return addUnionGlobField(fieldName, globAnnotations, Arrays.asList(types));
    }

    /**
     * @deprecated see {@link #addUnionGlobField(String, Collection, Supplier[])}; use
     * {@link #addUnionGlobArrayField(String, Collection, Collection)}.
     */
    @Deprecated
    default GlobTypeBuilder addUnionGlobArrayField(String fieldName, Collection<Glob> globAnnotations, Supplier<GlobType>[] types) {
        return addUnionGlobArrayField(fieldName, globAnnotations, Arrays.asList(types));
    }

    /**
     * Declares a {@code String} field and returns it. All the {@code declareXxxField} methods behave the same:
     * the field is appended after the ones already declared, carries the given annotations
     * ({@code KeyField.ZERO}, {@code Comment.create("...")}...), and its name must be unique in the type.
     *
     * @throws org.globsframework.core.utils.exceptions.ItemAlreadyExists if the type already has a field with
     *         that name
     */
    StringField declareStringField(String fieldName, Collection<Glob> annotations);

    StringArrayField declareStringArrayField(String fieldName, Collection<Glob> globAnnotations);

    IntegerField declareIntegerField(String fieldName, Collection<Glob> annotations);

    DoubleArrayField declareDoubleArrayField(String fieldName, Collection<Glob> annotations);

    BooleanField declareBooleanField(String fieldName, Collection<Glob> annotations);

    BooleanArrayField declareBooleanArrayField(String fieldName, Collection<Glob> annotations);

    IntegerArrayField declareIntegerArrayField(String fieldName, Collection<Glob> annotations);

    DoubleField declareDoubleField(String fieldName, Collection<Glob> annotations);

    BigDecimalField declareBigDecimalField(String fieldName, Collection<Glob> annotations);

    BigDecimalArrayField declareBigDecimalArrayField(String fieldName, Collection<Glob> annotations);

    DateField declareDateField(String fieldName, Collection<Glob> annotations);

    DateTimeField declareDateTimeField(String fieldName, Collection<Glob> annotations);

    LongField declareLongField(String fieldName, Collection<Glob> annotations);

    LongArrayField declareLongArrayField(String fieldName, Collection<Glob> annotations);

    BytesField declareBytesField(String fieldName, Collection<Glob> annotations);

    /**
     * Declares a field holding one Glob of the given type (a nested object, in JSON).
     * <p>
     * The type is given as a {@code Supplier}, called when the field is first used, so the target may be
     * declared later or be the type being built. In a {@code static} block, name the class:
     * {@code () -> TreeNode.TYPE} compiles where {@code () -> TYPE} does not ({@code TYPE} is not assigned yet).
     * {@code <T>} is a free type parameter; declare the constant as {@code GlobField<?>}.
     */
    <T> GlobField<T> declareGlobField(String fieldName, Supplier<GlobType> globType, Collection<Glob> annotations);

    /**
     * Declares a field holding an array of Globs of the given type ({@code Glob[]}). See
     * {@link #declareGlobField(String, Supplier, Collection)} for the {@code Supplier}.
     */
    <T> GlobArrayField<T> declareGlobArrayField(String fieldName, Supplier<GlobType> globType, Collection<Glob> annotations);

    /**
     * Declares a field whose value is one Glob of any of the given types (a tagged union): JSON writes it as
     * an object keyed by the type name of the value.
     * <pre>{@code
     * SHAPE = builder.declareGlobUnionField("shape", List.of(() -> Circle.TYPE, () -> Rect.TYPE));
     * }</pre>
     * Read the kind back with {@code glob.get(SHAPE).getType()}. One {@code Supplier} per type, as for
     * {@link #declareGlobField(String, Supplier, Collection)}, so that the types can reference each other
     * whatever the order in which their classes are initialised.
     */
    GlobUnionField declareGlobUnionField(String fieldName, Collection<Supplier<GlobType>> types, Collection<Glob> annotations);

    /**
     * Declares a field whose value is an array of Globs, each of any of the given types. See
     * {@link #declareGlobUnionField(String, Collection, Collection)}.
     */
    GlobArrayUnionField declareGlobUnionArrayField(String fieldName, Collection<Supplier<GlobType>> types, Collection<Glob> annotations);

    /**
     * @deprecated a {@code Supplier<GlobType>[]} can only be created raw, hence unchecked; use
     * {@link #declareGlobUnionField(String, Collection, Collection)} with {@code List.of(...)}.
     */
    @Deprecated
    default GlobUnionField declareGlobUnionField(String fieldName, Supplier<GlobType>[] types, Collection<Glob> annotations) {
        return declareGlobUnionField(fieldName, Arrays.asList(types), annotations);
    }

    /**
     * @deprecated see {@link #declareGlobUnionField(String, Supplier[], Collection)}; use
     * {@link #declareGlobUnionArrayField(String, Collection, Collection)}.
     */
    @Deprecated
    default GlobArrayUnionField declareGlobUnionArrayField(String fieldName, Supplier<GlobType>[] types, Collection<Glob> annotations) {
        return declareGlobUnionArrayField(fieldName, Arrays.asList(types), annotations);
    }

    /**
     * Declares a field whose kind is only known at runtime (a type built from a description, from a database
     * schema...). Cast the result, or use {@code asStringField()}... on it.
     *
     * @throws RuntimeException for {@code Glob}, {@code GlobArray}, {@code GlobUnion} and
     *                          {@code GlobUnionArray}, which need their target types: use the dedicated
     *                          methods
     */
    Field declare(String fieldName, DataType dataType, Collection<Glob> annotations);

    /**
     * Declares in this type a copy of a field of another type: same kind, default value and annotations
     * ({@code KeyField} included, so a key field stays a key field), under a new name. Handy to build a
     * projection or a derived type. The new field belongs to this type; it is not interchangeable with
     * {@code field}.
     */
    Field declareFrom(String fieldName, Field field);

    default GlobTypeBuilder addStringField(String fieldName, Glob... annotations) {
        return addStringField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addIntegerField(String fieldName, Glob... annotations) {
        return addIntegerField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addDoubleField(String fieldName, Glob... annotations) {
        return addDoubleField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addLongField(String fieldName, Glob... annotations) {
        return addLongField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addIntegerArrayField(String fieldName, Glob... annotations) {
        return addIntegerArrayField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addLongArrayField(String fieldName, Glob... annotations) {
        return addLongArrayField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addBooleanField(String fieldName, Glob... annotations) {
        return addBooleanField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addBooleanArrayField(String fieldName, Glob... annotations) {
        return addBooleanArrayField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addBigDecimalField(String fieldName, Glob... annotations) {
        return addBigDecimalField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addBigDecimalArrayField(String fieldName, Glob... annotations) {
        return addBigDecimalArrayField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addDateField(String fieldName, Glob... annotations) {
        return addDateField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addDateTimeField(String fieldName, Glob... annotations) {
        return addDateTimeField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addDoubleArrayField(String fieldName, Glob... annotations) {
        return addDoubleArrayField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addStringArrayField(String fieldName, Glob... annotations) {
        return addStringArrayField(fieldName, Arrays.asList(annotations));
    }

    default GlobTypeBuilder addBytesField(String fieldName, Glob... annotations) {
        return addBytesField(fieldName, Arrays.asList(annotations));
    }

    default StringField declareStringField(String fieldName, Glob... annotations) {
        return declareStringField(fieldName, Arrays.asList(annotations));
    }

    default StringArrayField declareStringArrayField(String fieldName, Glob... annotations) {
        return declareStringArrayField(fieldName, Arrays.asList(annotations));
    }

    default IntegerField declareIntegerField(String fieldName, Glob... annotations) {
        return declareIntegerField(fieldName, Arrays.asList(annotations));
    }

    default IntegerArrayField declareIntegerArrayField(String fieldName, Glob... annotations) {
        return declareIntegerArrayField(fieldName, Arrays.asList(annotations));
    }

    default BooleanField declareBooleanField(String fieldName, Glob... annotations) {
        return declareBooleanField(fieldName, Arrays.asList(annotations));
    }

    default BooleanArrayField declareBooleanArrayField(String fieldName, Glob... annotations) {
        return declareBooleanArrayField(fieldName, Arrays.asList(annotations));
    }

    default DoubleField declareDoubleField(String fieldName, Glob... annotations) {
        return declareDoubleField(fieldName, Arrays.asList(annotations));
    }

    default DoubleArrayField declareDoubleArrayField(String fieldName, Glob... annotations) {
        return declareDoubleArrayField(fieldName, Arrays.asList(annotations));
    }

    default LongField declareLongField(String fieldName, Glob... annotations) {
        return declareLongField(fieldName, Arrays.asList(annotations));
    }

    default BigDecimalField declareBigDecimalField(String fieldName, Glob... annotations) {
        return declareBigDecimalField(fieldName, Arrays.asList(annotations));
    }

    default BigDecimalArrayField declareBigDecimalArrayField(String fieldName, Glob... annotations) {
        return declareBigDecimalArrayField(fieldName, Arrays.asList(annotations));
    }

    default BytesField declareBytesField(String fieldName, Glob... annotations) {
        return declareBytesField(fieldName, Arrays.asList(annotations));
    }

    default LongArrayField declareLongArrayField(String fieldName, Glob... annotations) {
        return declareLongArrayField(fieldName, Arrays.asList(annotations));
    }

    default DateField declareDateField(String fieldName, Glob... annotations) {
        return declareDateField(fieldName, Arrays.asList(annotations));
    }

    default DateTimeField declareDateTimeField(String fieldName, Glob... annotations) {
        return declareDateTimeField(fieldName, Arrays.asList(annotations));
    }

    default <T> GlobField<T> declareGlobField(String fieldName, Supplier<GlobType> globType, Glob... annotations) {
        return declareGlobField(fieldName, globType, Arrays.asList(annotations));
    }

    default <T> GlobArrayField<T> declareGlobArrayField(String fieldName, Supplier<GlobType> globType, Glob... annotations) {
        return declareGlobArrayField(fieldName, globType, Arrays.asList(annotations));
    }

    default GlobUnionField declareGlobUnionField(String fieldName, Collection<Supplier<GlobType>> types, Glob... annotations) {
        return declareGlobUnionField(fieldName, types, Arrays.asList(annotations));
    }

    default GlobArrayUnionField declareGlobUnionArrayField(String fieldName, Collection<Supplier<GlobType>> types, Glob... annotations) {
        return declareGlobUnionArrayField(fieldName, types, Arrays.asList(annotations));
    }

    /**
     * @deprecated use {@link #declareGlobUnionField(String, Collection, Glob...)} with {@code List.of(...)}.
     */
    @Deprecated
    default GlobUnionField declareGlobUnionField(String fieldName, Supplier<GlobType>[] types, Glob... annotations) {
        return declareGlobUnionField(fieldName, Arrays.asList(types), Arrays.asList(annotations));
    }

    /**
     * @deprecated use {@link #declareGlobUnionArrayField(String, Collection, Glob...)} with {@code List.of(...)}.
     */
    @Deprecated
    default GlobArrayUnionField declareGlobUnionArrayField(String fieldName, Supplier<GlobType>[] types, Glob... annotations) {
        return declareGlobUnionArrayField(fieldName, Arrays.asList(types), Arrays.asList(annotations));
    }

    /**
     * Attaches an arbitrary object to the type, retrieved with {@code type.getRegistered(klass)}: how a
     * module stores a per-type service or cache without a static map (globs uses it for {@code LinkRegister}).
     * Unlike an annotation, it is not a Glob and is not serialized. Registering twice for the same class keeps
     * the last one.
     */
    <T> GlobTypeBuilder register(Class<T> klass, T t);

    /**
     * Completes the type and returns it; calling it again returns the same instance. (There is no
     * {@code get()}.)
     * <p>
     * Declare every field, annotation and index before calling it: the builder does not detect a declaration
     * made afterwards, and the field it returns is not part of the type.
     */
    GlobType build();

    /**
     * Whether a field of that name was already declared. Only before {@link #build()}: afterwards the builder
     * has released its fields and the call fails; ask the type ({@code type.hasField(name)}) instead.
     */
    boolean isKnown(String fieldName);

    /**
     * Declares a unique index on one field: at most one Glob per value. Indexes are metadata: a
     * {@code GlobRepository} uses them for {@code findByIndex}, and globs-sql creates them in the database
     * ({@code createTable} / {@code createIndexes}).
     *
     * @param name the index name, unique in the type
     */
    UniqueIndex addUniqueIndex(String name, Field field);

    /**
     * Declares a non-unique index on one field. See {@link #addUniqueIndex(String, Field)}.
     */
    NotUniqueIndex addNotUniqueIndex(String name, Field field);

    /**
     * Declares a non-unique index on several fields, in the given order. See
     * {@link #addUniqueIndex(String, Field)}.
     */
    MultiFieldNotUniqueIndex addMultiFieldNotUniqueIndex(String name, Field... fields);

    /**
     * Declares a unique index on several fields together. See {@link #addUniqueIndex(String, Field)}.
     */
    MultiFieldUniqueIndex addMultiFieldUniqueIndex(String name, Field... fields);

    /**
     * Starts a field that needs more than its annotations — what is registered on it, fixed once the field is
     * built: {@code buildField("name", annotations...).register(Foo.class, foo).asStringField()}.
     */
    FieldBuilder buildField(String name, Glob... annotations);
}
