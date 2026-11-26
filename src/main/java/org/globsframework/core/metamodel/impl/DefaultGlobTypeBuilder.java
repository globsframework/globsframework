package org.globsframework.core.metamodel.impl;

import org.globsframework.core.metamodel.FieldBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.annotations.*;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.fields.impl.*;
import org.globsframework.core.metamodel.index.*;
import org.globsframework.core.metamodel.index.NotUniqueIndex;
import org.globsframework.core.metamodel.index.impl.DefaultMultiFieldNotUniqueIndex;
import org.globsframework.core.metamodel.index.impl.DefaultMultiFieldUniqueIndex;
import org.globsframework.core.metamodel.index.impl.DefaultNotUniqueIndex;
import org.globsframework.core.metamodel.index.impl.DefaultUniqueIndex;
import org.globsframework.core.metamodel.type.DataType;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.Key;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Supplier;

public class DefaultGlobTypeBuilder implements GlobTypeBuilder {
    private Supplier<GlobType> type;
    private DefaultFieldFactory factory;
    private int index;
    private int keyIndex;
    private Map<String, Field> fields;
    private String name;
    private List<Glob> annotations;
    private Map<Class<?>, Object> registered;
    private Map<String, Index> indices;

    public DefaultGlobTypeBuilder(String name, Collection<Glob> annotations) {
        this.name = name;
        type = new CreateSupplier(this);
        this.annotations = new ArrayList<>(annotations);
        fields = new LinkedHashMap<>();
        factory = new DefaultFieldFactory(name, type, fields);
    }

    static class CreateSupplier implements Supplier<GlobType>{
        public GlobType globType;
        public DefaultGlobTypeBuilder typeBuilder;

        public CreateSupplier(DefaultGlobTypeBuilder typeBuilder) {
            this.typeBuilder = typeBuilder;
        }

        // not synchronized => call by build() before any use possible of the GlobType
        @Override
        public GlobType get() {
            if (globType == null) {
                globType = typeBuilder.createGlobType();
                typeBuilder = null;
                for (Field field : globType.getFields()) {
                    ((AbstractField) field).typeComplete(globType);
                }
            }
            return globType;
        }
    }

    private GlobType createGlobType() {
        final DefaultGlobType defaultGlobType = new DefaultGlobType(name, fields, registered, annotations, indices, keyIndex);
        fields = null;
        registered = null;
        annotations = null;
        indices = null;
        keyIndex = -1;
        return defaultGlobType;
    }

    public static GlobTypeBuilder init(String typeName) {
        return new DefaultGlobTypeBuilder(typeName);
    }

    public DefaultGlobTypeBuilder(String typeName) {
        this(typeName, Collections.emptyList());
    }

    public static GlobTypeBuilder init(String name, Collection<Glob> annotations) {
        return new DefaultGlobTypeBuilder(name, annotations);
    }

    private HashMap<Key, Glob> adaptAnnotation(Collection<Glob> annotations) {
        HashMap<Key, Glob> container = new HashMap<>((int) (annotations.size() / 0.75));
        for (Glob annotation : annotations) {
            if (annotation != null) {
                container.put(annotation.getKey(), annotation);
            }
        }
        return container;
    }

    public GlobTypeBuilder addAnnotation(Glob annotation) {
        annotations.add(annotation);
        return this;
    }

    public GlobTypeBuilder addAnnotations(Collection<Glob> annotations) {
        this.annotations.addAll(annotations);
        return this;
    }

    public GlobTypeBuilder addStringField(String fieldName, Collection<Glob> annotations) {
        createStringField(fieldName, annotations, null);
        return this;
    }

    DefaultStringField createStringField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob defaultValue = annotations.get(DefaultString.KEY);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultStringField field = factory.addString(fieldName, keyPos != -1, keyPos, index,
                defaultValue != null ? defaultValue.get(DefaultString.VALUE) : null, annotations, registered);
        index++;
        return field;
    }

    public GlobTypeBuilder addStringArrayField(String fieldName, Collection<Glob> annotations) {
        createStringArrayField(fieldName, annotations, null);
        return this;
    }

    DefaultStringArrayField createStringArrayField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultStringArrayField field = factory.addStringArray(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return field;
    }

    public GlobTypeBuilder addIntegerField(String fieldName, Collection<Glob> globAnnotations) {
        createIntegerField(fieldName, globAnnotations, null);
        return this;
    }

    DefaultIntegerField createIntegerField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob defaultValue = annotations.get(DefaultInteger.KEY);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultIntegerField field = factory.addInteger(fieldName, keyPos != -1, keyPos, index,
                defaultValue != null ? defaultValue.get(DefaultInteger.VALUE) : null, annotations, registered);
        index++;
        return field;
    }

    private int getOrUpdateKeyPos(HashMap<Key, Glob> annotations) {
        Glob key = annotations.get(KeyField.UNIQUE_KEY);
        int keyPos = -1;
        if (key != null) {
            if ((keyPos = key.get(KeyField.INDEX, -1)) == -1) {
                keyPos = keyIndex++;
                Glob glob = KeyField.create(keyPos);
                annotations.put(glob.getKey(), glob); // replace, the HashContainer is the same.
            } else {
                keyIndex = Math.max(keyIndex, keyPos + 1);
            }
        }
        return keyPos;
    }

    DefaultIntegerArrayField createIntegerArrayField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultIntegerArrayField field = factory.addIntegerArray(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return field;
    }

    public GlobTypeBuilder addDoubleField(String fieldName, Collection<Glob> globAnnotations) {
        createDoubleField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addDoubleArrayField(String fieldName, Collection<Glob> globAnnotations) {
        createDoubleArrayField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addIntegerArrayField(String fieldName, Collection<Glob> globAnnotations) {
        createIntegerArrayField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addLongArrayField(String fieldName, Collection<Glob> globAnnotations) {
        createLongArrayField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addBigDecimalField(String fieldName, Collection<Glob> globAnnotations) {
        createBigDecimalField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addBigDecimalArrayField(String fieldName, Collection<Glob> globAnnotations) {
        createBigDecimalArrayField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addDateField(String fieldName, Collection<Glob> globAnnotations) {
        createDateField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addDateTimeField(String fieldName, Collection<Glob> globAnnotations) {
        createDateTimeField(fieldName, globAnnotations, null);
        return this;
    }

    DefaultDoubleField createDoubleField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob defaultValue = annotations.get(DefaultDouble.KEY);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultDoubleField doubleField = factory.addDouble(fieldName, keyPos != -1, keyPos, index,
                defaultValue != null ? defaultValue.get(DefaultDouble.VALUE) : null, annotations, registered);
        index++;
        return doubleField;
    }

    DefaultDoubleArrayField createDoubleArrayField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultDoubleArrayField field = factory.addDoubleArray(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return field;
    }

    DefaultBigDecimalField createBigDecimalField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob defaultValue = annotations.get(DefaultBigDecimal.KEY);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultBigDecimalField bigDecimalField = factory.addBigDecimal(fieldName, keyPos != -1, keyPos, index,
                defaultValue != null ? defaultValue.get(DefaultBigDecimal.VALUE) : null, annotations, registered);
        index++;
        return bigDecimalField;
    }

    DefaultBigDecimalArrayField createBigDecimalArrayField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultBigDecimalArrayField bigDecimalArrayField =
                factory.addBigDecimalArray(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return bigDecimalArrayField;
    }

    DefaultDateTimeField createDateTimeField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultDateTimeField dateTimeField = factory.addDateTime(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return dateTimeField;
    }

    DefaultDateField createDateField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultDateField dateField = factory.addDate(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return dateField;
    }


    public GlobTypeBuilder addLongField(String fieldName, Collection<Glob> globAnnotations) {
        createLongField(fieldName, globAnnotations, null);
        return this;
    }

    DefaultLongField createLongField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob defaultValue = annotations.get(DefaultLong.KEY);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultLongField longField = factory.addLong(fieldName, keyPos != -1, keyPos, index,
                defaultValue != null ? defaultValue.get(DefaultLong.VALUE) : null, annotations, registered);
        index++;
        return longField;
    }

    DefaultLongArrayField createLongArrayField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultLongArrayField field = factory.addLongArray(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return field;
    }

    public GlobTypeBuilder addBooleanArrayField(String fieldName, Collection<Glob> globAnnotations) {
        createBooleanArrayField(fieldName, globAnnotations, null);
        return this;
    }

    DefaultBooleanArrayField createBooleanArrayField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultBooleanArrayField field = factory.addBooleanArray(fieldName, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return field;
    }

    public GlobTypeBuilder addBooleanField(String fieldName, Collection<Glob> globAnnotations) {
        createBooleanField(fieldName, globAnnotations, null);
        return this;
    }

    DefaultBooleanField createBooleanField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob defaultValue = annotations.get(DefaultBoolean.KEY);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultBooleanField field = factory.addBoolean(fieldName, keyPos != -1, keyPos, index,
                defaultValue != null ? defaultValue.get(DefaultBoolean.VALUE) : null, annotations, registered);
        index++;
        return field;
    }

    public GlobTypeBuilder addBytesField(String fieldName, Collection<Glob> globAnnotations) {
        createBytesField(fieldName, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addGlobField(String fieldName, Collection<Glob> globAnnotations, Supplier<GlobType> type) {
        createGlobField(fieldName, type, globAnnotations, null);
        return this;
    }


    public GlobTypeBuilder addGlobArrayField(String fieldName, Collection<Glob> globAnnotations, Supplier<GlobType> type) {
        createGlobArrayField(fieldName, type, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addUnionGlobField(String fieldName, Collection<Glob> globAnnotations, Collection<Supplier<GlobType>> types) {
        createGlobUnionField(fieldName, types, globAnnotations, null);
        return this;
    }

    public GlobTypeBuilder addUnionGlobArrayField(String fieldName, Collection<Glob> globAnnotations, Collection<Supplier<GlobType>> types) {
        createGlobUnionArrayField(fieldName, types, globAnnotations, null);
        return this;
    }

    DefaultBytesField createBytesField(String fieldName, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        DefaultBytesField field = factory.addBytes(fieldName, index, annotations, registered);
        index++;
        return field;
    }

    <T> GlobField<T> createGlobField(String fieldName, Supplier<GlobType> globType, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultGlobField<T> field = factory.addGlob(fieldName, globType, keyPos != -1, keyPos, index, annotations, registered);
        index++;
        return field;
    }

    <T> GlobArrayField<T> createGlobArrayField(String fieldName, Supplier<GlobType> globType, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        int keyPos = getOrUpdateKeyPos(annotations);
        DefaultGlobArrayField<T> field = factory.addGlobArray(fieldName, globType, keyPos != -1,
                keyPos, index, annotations, registered);
        index++;
        return field;
    }

    GlobUnionField createGlobUnionField(String fieldName,
                                        Collection<Supplier<GlobType>> types,
                                        Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob key = annotations.get(KeyField.UNIQUE_KEY);
        if (key != null) {
            throw new RuntimeException(fieldName + " of type unionField cannot be a key");
        }
        DefaultGlobUnionField field = factory.addGlobUnion(fieldName, toArray(types), index, annotations, registered);
        index++;
        return field;
    }

    GlobArrayUnionField createGlobUnionArrayField(String fieldName, Collection<Supplier<GlobType>> types, Collection<Glob> globAnnotations, Map<Class<?>, Object> registered) {
        HashMap<Key, Glob> annotations = adaptAnnotation(globAnnotations);
        Glob key = annotations.get(KeyField.UNIQUE_KEY);
        if (key != null) {
            throw new RuntimeException(fieldName + " of type unionField cannot be a key");
        }
        DefaultGlobUnionArrayField field = factory.addGlobArrayUnion(fieldName, toArray(types), index, annotations, registered);
        index++;
        return field;
    }

    // the one place a Supplier<GlobType>[] is created: generic arrays can only be created raw
    @SuppressWarnings("unchecked")
    private static Supplier<GlobType>[] toArray(Collection<Supplier<GlobType>> types) {
        return types.toArray(new Supplier[0]);
    }

    public StringField declareStringField(String fieldName, Collection<Glob> globAnnotations) {
        return createStringField(fieldName, globAnnotations, null);
    }

    public StringArrayField declareStringArrayField(String fieldName, Collection<Glob> globAnnotations) {
        return createStringArrayField(fieldName, globAnnotations, null);
    }

    public IntegerField declareIntegerField(String fieldName, Collection<Glob> annotations) {
        return createIntegerField(fieldName, annotations, null);
    }

    public IntegerArrayField declareIntegerArrayField(String fieldName, Collection<Glob> annotations) {
        return createIntegerArrayField(fieldName, annotations, null);
    }

    public DoubleField declareDoubleField(String fieldName, Collection<Glob> annotations) {
        return createDoubleField(fieldName, annotations, null);
    }

    public DoubleArrayField declareDoubleArrayField(String fieldName, Collection<Glob> annotations) {
        return createDoubleArrayField(fieldName, annotations, null);
    }

    public BigDecimalField declareBigDecimalField(String fieldName, Collection<Glob> annotations) {
        return createBigDecimalField(fieldName, annotations, null);
    }

    public BigDecimalArrayField declareBigDecimalArrayField(String fieldName, Collection<Glob> annotations) {
        return createBigDecimalArrayField(fieldName, annotations, null);
    }

    public BooleanField declareBooleanField(String fieldName, Collection<Glob> annotations) {
        return createBooleanField(fieldName, annotations, null);
    }

    public BooleanArrayField declareBooleanArrayField(String fieldName, Collection<Glob> annotations) {
        return createBooleanArrayField(fieldName, annotations, null);
    }

    public DateField declareDateField(String fieldName, Collection<Glob> annotations) {
        return createDateField(fieldName, annotations, null);
    }

    public DateTimeField declareDateTimeField(String fieldName, Collection<Glob> annotations) {
        return createDateTimeField(fieldName, annotations, null);
    }

    public LongField declareLongField(String fieldName, Collection<Glob> annotations) {
        return createLongField(fieldName, annotations, null);
    }

    public LongArrayField declareLongArrayField(String fieldName, Collection<Glob> annotations) {
        return createLongArrayField(fieldName, annotations, null);
    }

    public BytesField declareBytesField(String fieldName, Collection<Glob> annotations) {
        return createBytesField(fieldName, annotations, null);
    }

    public <T>  GlobField<T> declareGlobField(String fieldName, Supplier<GlobType> globType, Collection<Glob> annotations) {
        return createGlobField(fieldName, globType, annotations, null);
    }

    public <T> GlobArrayField<T> declareGlobArrayField(String fieldName, Supplier<GlobType> globType, Collection<Glob> annotations) {
        return createGlobArrayField(fieldName, globType, annotations, null);
    }

    public GlobUnionField declareGlobUnionField(String fieldName, Collection<Supplier<GlobType>> types, Collection<Glob> annotations) {
        return createGlobUnionField(fieldName, types, annotations, null);
    }

    public GlobArrayUnionField declareGlobUnionArrayField(String fieldName, Collection<Supplier<GlobType>> types, Collection<Glob> annotations) {
        return createGlobUnionArrayField(fieldName, types, annotations, null);
    }

    public Field declare(String fieldName, DataType dataType, Collection<Glob> annotations) {
        if (fieldName == null) {
            throw new RuntimeException("field name can not be null");
        }
        switch (dataType) {
            case String:
                return declareStringField(fieldName, annotations);
            case StringArray:
                return declareStringArrayField(fieldName, annotations);
            case Double:
                return declareDoubleField(fieldName, annotations);
            case DoubleArray:
                return declareDoubleArrayField(fieldName, annotations);
            case BigDecimal:
                return declareBigDecimalField(fieldName, annotations);
            case BigDecimalArray:
                return declareBigDecimalArrayField(fieldName, annotations);
            case Long:
                return declareLongField(fieldName, annotations);
            case LongArray:
                return declareLongArrayField(fieldName, annotations);
            case Integer:
                return declareIntegerField(fieldName, annotations);
            case IntegerArray:
                return declareIntegerArrayField(fieldName, annotations);
            case Boolean:
                return declareBooleanField(fieldName, annotations);
            case BooleanArray:
                return declareBooleanArrayField(fieldName, annotations);
            case Date:
                return declareDateField(fieldName, annotations);
            case DateTime:
                return declareDateTimeField(fieldName, annotations);
            case Bytes:
                return declareBytesField(fieldName, annotations);
        }
        throw new RuntimeException("creation of " + dataType + " not possible without additional parameter (globType)");
    }

    /*
    TODO : remove annotations FieldName, Index, DefaultValue from annotations : it is a duplication.
    Or replace them here with the
     */

    public Field declareFrom(String name, Field field) {
        boolean isKeyField = field.isKeyField();
        final HashMap<Key, Glob> hashContainer = new HashMap<>();
        field.streamAnnotations().forEach(glob -> hashContainer.put(glob.getKey(), glob));

        Field newField = switch (field.getDataType()) {
            case String -> factory.addString(name, field.isKeyField(), keyIndex, index,
                    ((String) field.getDefaultValue()), hashContainer, null);
            case StringArray -> factory.addStringArray(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case Double ->
                    factory.addDouble(name, field.isKeyField(), keyIndex, index, ((Double) field.getDefaultValue()),
                            hashContainer, null);
            case DoubleArray -> factory.addDoubleArray(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case BigDecimal ->
                    factory.addBigDecimal(name, field.isKeyField(), keyIndex, index, ((BigDecimal) field.getDefaultValue()),
                            hashContainer, null);
            case BigDecimalArray ->
                    factory.addBigDecimalArray(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case Long -> factory.addLong(name, field.isKeyField(), keyIndex, index, ((Long) field.getDefaultValue()),
                    hashContainer, null);
            case LongArray -> factory.addLongArray(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case Integer ->
                    factory.addInteger(name, field.isKeyField(), keyIndex, index, ((Integer) field.getDefaultValue()),
                            hashContainer, null);
            case IntegerArray -> factory.addIntegerArray(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case Boolean ->
                    factory.addBoolean(name, field.isKeyField(), keyIndex, index, ((Boolean) field.getDefaultValue()),
                            hashContainer, null);
            case BooleanArray -> factory.addBooleanArray(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case Date -> factory.addDate(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case DateTime -> factory.addDateTime(name, field.isKeyField(), keyIndex, index, hashContainer, null);
            case Bytes -> factory.addBytes(name, index, hashContainer, null);
            case Glob ->
                    factory.addGlob(name, () -> ((GlobField<?>) field).getTargetType(), isKeyField, keyIndex, index, hashContainer, null);
            case GlobArray ->
                    factory.addGlobArray(name, () ->((GlobArrayField<?>) field).getTargetType(), isKeyField, keyIndex, index, hashContainer, null);
            case GlobUnion ->
                    factory.addGlobUnion(name, getSupplier(((GlobUnionField) field).getTargetTypes()), index, hashContainer, null);
            case GlobUnionArray ->
                    factory.addGlobArrayUnion(name, getSupplier(((GlobArrayUnionField) field).getTargetTypes()), index, hashContainer, null);
        };
        index++;
        if (isKeyField) {
            keyIndex++;
        }
        return newField;
    }

    Supplier<GlobType>[] getSupplier(Collection<GlobType> types) {
        return toArray(types.stream().<Supplier<GlobType>>map(globType -> () -> globType).toList());
    }

    public <T> GlobTypeBuilder register(Class<T> klass, T t) {
        if (registered == null) {
            registered = new HashMap<>(4);
        }
        registered.put(klass, t);
        return this;
    }

    public GlobType build() {
        return type.get();
    }

    public boolean isKnown(String fieldName) {
        return fields.containsKey(fieldName);
    }

    @Override
    public UniqueIndex addUniqueIndex(String name, Field field) {
        final DefaultUniqueIndex defaultUniqueIndex = new DefaultUniqueIndex(name, field);
        addIndex(name, defaultUniqueIndex);
        return defaultUniqueIndex;
    }

    private void addIndex(String name, Index defaultUniqueIndex) {
        if (indices == null){
            indices = new HashMap<>();
        }
        indices.put(name, defaultUniqueIndex);
    }

    @Override
    public NotUniqueIndex addNotUniqueIndex(String name, Field field) {
        final DefaultNotUniqueIndex defaultNotUniqueIndex = new DefaultNotUniqueIndex(name, field);
        addIndex(name, defaultNotUniqueIndex);
        return defaultNotUniqueIndex;
    }

    @Override
    public MultiFieldNotUniqueIndex addMultiFieldNotUniqueIndex(String name, Field... fields) {
        final DefaultMultiFieldNotUniqueIndex defaultMultiFieldNotUniqueIndex = new DefaultMultiFieldNotUniqueIndex(name, fields);
        addIndex(name, defaultMultiFieldNotUniqueIndex);
        return defaultMultiFieldNotUniqueIndex;
    }

    @Override
    public MultiFieldUniqueIndex addMultiFieldUniqueIndex(String name, Field... fields) {
        final DefaultMultiFieldUniqueIndex defaultMultiFieldUniqueIndex = new DefaultMultiFieldUniqueIndex(name, fields);
        addIndex(name, defaultMultiFieldUniqueIndex);
        return defaultMultiFieldUniqueIndex;
    }

    @Override
    public FieldBuilder buildField(String name, Glob... annotations) {
        return new DefaultFieldBuilder(this, name, Arrays.asList(annotations));
    }

}
