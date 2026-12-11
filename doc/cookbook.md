# Globs core cookbook

`org.globsframework:globs` — the metamodel (`GlobType`, `Field`), the data (`Glob`) and the in-memory
repository. Java 21. Every snippet is executed by
`src/test/java/org/globsframework/core/doc/CookbookTest.java`: keep the two in sync.

Other modules have their own cookbook, to read when the task uses them: `globs-gson` (JSON),
`globs-sql` (repo `globs-db`, relational databases).

## Mental model

- A `GlobType` is a runtime schema: a name, an ordered list of typed `Field`s, and annotations.
- A `Glob` is a record of one `GlobType`: `glob.get(field)`. A `MutableGlob` adds `set(field, value)`.
- Each field of a Glob is either **unset** or **set** (possibly to `null`). `isSet(f)` tells them apart;
  `get(f)` on an unset field returns `null`. Serializers rely on it: unset fields are not written.
- Annotations are themselves Globs, attached to a type or a field, and looked up by `Key`.
- Generic code walks `type.getFields()` (or a visitor) instead of using reflection.

```java
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.annotations.Comment;      // KeyField, FieldName, AllCoreAnnotations…
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.fields.*;                 // Field, StringField, GlobField, GlobArrayField,
                                                                   // GlobUnionField, …ArrayField, FieldValueVisitor
import org.globsframework.core.model.*;                            // Glob, MutableGlob, Key, KeyBuilder, FieldValue,
                                                                   // GlobRepository, GlobRepositoryBuilder,
                                                                   // ChangeSet, ChangeSetListener
```

## Declare a type

```java
public class Person {
    public static final GlobType TYPE;
    public static final IntegerField ID;
    public static final StringField NAME;
    public static final DateField BIRTH_DATE;          // java.time.LocalDate
    public static final StringArrayField TAGS;          // String[]
    public static final GlobField<?> ADDRESS;           // one nested Glob
    public static final GlobArrayField<?> PREVIOUS;     // Glob[]

    static {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Person");   // type name
        ID = builder.declareIntegerField("id", KeyField.ZERO);   // key field #0; annotations are varargs
        NAME = builder.declareStringField("name");               // field name = JSON name / column name
        BIRTH_DATE = builder.declareDateField("birthDate");
        TAGS = builder.declareStringArrayField("tags");
        ADDRESS = builder.declareGlobField("address", () -> Address.TYPE);      // Supplier: allows cycles
        PREVIOUS = builder.declareGlobArrayField("previous", () -> Address.TYPE);
        TYPE = builder.build();                                   // build(), not get()
    }
}
```

- Field kinds: `declare{String,Integer,Long,Double,Boolean,BigDecimal,Date,DateTime,Bytes}Field`, the
  `…ArrayField` variants (`int[]`, `long[]`, `double[]`, `boolean[]`, `String[]`, `BigDecimal[]`),
  `declareGlobField`, `declareGlobArrayField`, and the unions below. `DateTimeField` holds a
  `ZonedDateTime`.
- Composite key: `KeyField.ZERO`, `KeyField.ONE`, … on each key field, in key order.
- A type that contains itself (a tree) names its own class in the `Supplier`: inside the `static` block,
  `() -> TYPE` does not compile (`TYPE` is not assigned yet), `() -> TreeNode.TYPE` does:

```java
public class TreeNode {
    public static final GlobType TYPE;
    public static final StringField LABEL;
    public static final GlobArrayField<?> CHILDREN;

    static {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("TreeNode");
        LABEL = builder.declareStringField("label");
        CHILDREN = builder.declareGlobArrayField("children", () -> TreeNode.TYPE);
        TYPE = builder.build();
    }
}
```
- `builder.addXxxField(...)` exists too: chainable, for types built at run time, but it does not hand back
  the `Field`; then use `type.getField("name").asStringField()`.

### Unions: a value of one of several types

```java
List<Supplier<GlobType>> kinds = List.of(() -> Circle.TYPE, () -> Rect.TYPE);
MAIN = builder.declareGlobUnionField("main", kinds);             // GlobUnionField: one Glob
SHAPES = builder.declareGlobUnionArrayField("shapes", kinds);    // GlobArrayUnionField: Glob[]

drawing.set(MAIN, rect).set(SHAPES, new Glob[]{circle, rect});
Glob main = drawing.get(MAIN);
if (main.getType() == Circle.TYPE) { … }                         // the kind is the Glob's type
```

The types are a `Collection<Supplier<GlobType>>`. The overloads taking a `Supplier<GlobType>[]` are
deprecated: such an array can only be created raw (`new Supplier[]{…}`), hence unchecked.
`unionField.getTargetTypes()` lists the allowed types. Mind the names: the builder method is
`declareGlobUnionArrayField`, the field class it returns is `GlobArrayUnionField` (there is no
`declareGlobArrayUnionField`).

## Create, read, copy

```java
MutableGlob p = Person.TYPE.instantiate()
        .set(Person.ID, 1)
        .set(Person.NAME, "Ada")
        .set(Person.PREVIOUS, new Glob[]{Address.TYPE.instantiate().set(Address.CITY, "Paris")});

p.get(Person.NAME);            // "Ada"
p.get(Person.ID, 0);           // default when null/unset (primitive-friendly overloads)
p.isSet(Person.BIRTH_DATE);    // false — and p.get(Person.BIRTH_DATE) == null
p.set(Person.BIRTH_DATE, null);
p.isSet(Person.BIRTH_DATE);    // true, p.isNull(Person.BIRTH_DATE) is true too
p.unset(Person.BIRTH_DATE);    // back to unset
p.getValue(field);             // untyped read (Object), for generic code
p.getKey();                    // Key built from the key fields

MutableGlob copy = p.duplicate();   // deep copy (arrays and nested Globs too), keeps set/unset state
```

## Keys

```java
Key key = KeyBuilder.newKey(Person.TYPE, 1);                 // single key field, else InvalidParameter
Key key2 = KeyBuilder.newKey(F1, v1, F2, v2);                // two key fields (the fields give the type)
key.get(Person.ID);                                          // read a key value
key.equals(person.getKey());                                 // keys are values
```

A composite key is built from field/value **pairs** — there is no `newKey(type, v1, v2)`:

```java
Key position = KeyBuilder.newKey(Stock.WAREHOUSE, "w1", Stock.SKU, "a");          // 2 fields (3: newKey(f1,v1,f2,v2,f3,v3))
Key same = KeyBuilder.create(Stock.TYPE).set(Stock.WAREHOUSE, "w1").set(Stock.SKU, "a").get();   // any number
```

`type.getKeyFields()` returns the key fields in **key order** (their `KeyField` index), whatever the
declaration order; `field.isKeyField()` and `field.getKeyIndex()` give the same per field.

## Generic code over any type (no reflection)

```java
for (Field field : glob.getType().getFields()) {             // declaration order
    if (!glob.isSet(field)) continue;
    Object value = glob.getValue(field);                     // null if set to null
    String name = field.getName();
    Object converted = value == null ? null : switch (field) { // Field is a sealed interface
        case GlobField<?> f -> convert((Glob) value);
        case GlobUnionField f -> convert((Glob) value);
        case GlobArrayField<?> f -> Arrays.stream((Glob[]) value).map(g -> g == null ? null : convert(g)).toList();
        case GlobArrayUnionField f -> Arrays.stream((Glob[]) value).map(g -> g == null ? null : convert(g)).toList();
        case IntegerArrayField f -> Arrays.stream((int[]) value).boxed().toList();
        case StringArrayField f -> Arrays.asList((String[]) value);
        default -> value;
    };
}
```

Writing through an untyped `Field` uses `setValue`: `set(field, value)` needs a typed field
(`StringField`, …). Applying the set fields of one Glob to another (a patch), explicit nulls included:

```java
for (Field field : source.getType().getFields()) {
    if (source.isSet(field)) {
        target.setValue(field, source.getValue(field));       // the value may be null: still set
    }
}
```

`setValue` stores the value as given: an array or a nested Glob is then **shared** by the two Globs. For an
independent copy of a whole Glob, use `glob.duplicate()` (deep: arrays and nested Globs are copied, set/unset
state kept) and change the copy.

`Field` permits exactly these kinds, with the Java type of their value — enough for an exhaustive `switch`:

| Scalar | Value | Array | Value |
| --- | --- | --- | --- |
| `StringField` | `String` | `StringArrayField` | `String[]` |
| `IntegerField` | `Integer` | `IntegerArrayField` | `int[]` |
| `LongField` | `Long` | `LongArrayField` | `long[]` |
| `DoubleField` | `Double` | `DoubleArrayField` | `double[]` |
| `BooleanField` | `Boolean` | `BooleanArrayField` | `boolean[]` |
| `BigDecimalField` | `BigDecimal` | `BigDecimalArrayField` | `BigDecimal[]` |
| `DateField` | `LocalDate` | | |
| `DateTimeField` | `ZonedDateTime` | | |
| `BytesField` | `byte[]` | | |
| `GlobField<?>` | `Glob` | `GlobArrayField<?>` | `Glob[]` |
| `GlobUnionField` | `Glob` | `GlobArrayUnionField` | `Glob[]` |

Other accessors: `type.getName()`, `type.getKeyFields()`, `type.getField("name")` (throws if absent),
`type.findField("name")` (null if absent), `field.getIndex()`, `field.getDataType()`,
`globField.getTargetType()`, `type.getFieldsWithAnnotation(key)`.

Visitors are the alternative to the `switch`: `glob.safeAccept(visitor)` calls `visitString(field,
value)`, `visitInteger(…)`, … **for set fields only**, in declaration order. Extend
`FieldValueVisitor.AbstractFieldValueVisitor` (no-op) or `AbstractWithErrorVisitor` (throws) and override
what you need. `field.safeAccept(FieldVisitor)` visits the metamodel without values.

## Annotations

An annotation is a class holding a `GlobType`. Valueless one:

```java
public class Sensitive {
    public static final GlobType TYPE;
    public static final Key UNIQUE_KEY;      // what you query with
    public static final Glob UNIQUE_GLOB;    // what you attach

    static {
        TYPE = GlobTypeBuilderFactory.create("Sensitive").build();
        UNIQUE_KEY = KeyBuilder.newEmptyKey(TYPE);
        UNIQUE_GLOB = TYPE.instantiate();
    }
}
```

With a value (like core's `Comment`): declare fields on the builder, keep `UNIQUE_KEY =
KeyBuilder.newEmptyKey(TYPE)`, and add a factory `create(value)` returning `TYPE.instantiate().set(…)`.

```java
StringField password = builder.declareStringField("password", Sensitive.UNIQUE_GLOB, Comment.create("hashed"));
password.hasAnnotation(Sensitive.UNIQUE_KEY);                // boolean
Glob c = password.findAnnotation(Comment.UNIQUE_KEY);        // null if absent; getAnnotation throws
c.get(Comment.VALUE);
```

The same methods exist on `GlobType` for type-level annotations (`builder.addAnnotation(glob)`).

Annotations are looked up by `Key`, never by Java class: there is no `hasAnnotation(Foo.class)`, no
`getAnnotations()`. To read core's own:

```java
field.streamAnnotations()                                    // every annotation Glob of the field
        .map(a -> a.getType().getName());
field.findAnnotation(KeyField.UNIQUE_KEY).get(KeyField.INDEX);   // position in the key (or field.getKeyIndex())
PRIORITY = builder.declareStringField("priority", EnumAnnotation.create(new String[]{"low", "high"}));
Optional<String[]> allowed = EnumAnnotation.listEnums(field);    // empty when the field has no allowed values
```

`EnumAnnotation` (allowed values of a string field, seen by schema generators such as OpenAPI) is in
`org.globsframework.core.metamodel.annotations`, with `KeyField`, `Comment`, `FieldName`, `DefaultString`….
`AllCoreAnnotations.MODEL` lists core's annotation types, for readers that rebuild a type from a
description (see the globs-gson cookbook).

## In-memory repository

```java
GlobRepository repo = GlobRepositoryBuilder.createEmpty();

repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a"), FieldValue.value(Item.QTY, 2));
repo.create(glob);                                     // or insert a whole Glob
Glob item = repo.find(KeyBuilder.newKey(Item.TYPE, "a"));    // null if absent; get(key) throws
repo.update(item.getKey(), Item.QTY, 5);               // one field
repo.update(item.getKey(), FieldValue.value(Item.QTY, 6));
repo.delete(item.getKey());
List<Glob> all = repo.getAll(Item.TYPE);
```

- `FieldValue` is built with `FieldValue.value(field, value)` or `new FieldValue(field, value)`; fields
  have no `value(...)`/`setValue(...)` method.
- `create` with an existing key throws `ItemAlreadyExists`; `update`/`delete` of a missing key throw
  `ItemNotFound` (check with `find` first).
- Do not modify a Glob returned by `find`: go through `update`, so that listeners are notified.

Change notification (`GlobRepository`, `GlobRepositoryBuilder`, `ChangeSet` and `ChangeSetListener` are all
in `org.globsframework.core.model`, not in `core.utils`):

```java
repo.addChangeListener(new ChangeSetListener() {
    public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        Set<Key> created = changeSet.getCreated(Item.TYPE);
        Set<Key> updated = changeSet.getUpdated(Item.TYPE);
        Set<Key> deleted = changeSet.getDeleted(Item.TYPE);
        Set<Key> any = changeSet.getChanged(Item.TYPE);
    }
    public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) { }
});
```

- Outside a change set, **each** `create`/`update`/`delete` notifies listeners immediately, with a
  `ChangeSet` holding that one change. An `update` that does not change the value notifies nothing.
- `repo.startChangeSet(); … repo.completeChangeSet();` groups several operations into one notification
  (nesting is counted; the outermost `complete` dispatches).
- `addTrigger(listener)` runs before the change listeners and may modify the repository; the listeners
  then see the trigger's changes too.
- `reset(globs, types…)` replaces the content and calls `globsReset`, not `globsChanged`.
- `create(Glob)` with a null single integer key assigns an id (and writes it into the Glob).

## Pitfalls

- Packages start with `org.globsframework.core`. `Field` is `org.globsframework.core.metamodel.fields.Field`
  (there is no `core.metamodel.Field`), and the annotations of other modules live in those modules
  (`org.globsframework.sql.annotations.DbFieldName`, `org.globsframework.json.annotations.IsJsonContent`),
  not in `core.metamodel.annotations`. An unused wrong import still breaks the build: leave it out.
- `GlobTypeBuilder.build()` returns the type; there is no `get()`.
- Annotations are `Glob`s: `KeyField.ZERO` is a `Glob`, not a `KeyField`. To choose annotations at run time,
  collect them in a `List<Glob>` and pass `list.toArray(Glob[]::new)` to `declareXxxField(name, Glob...)`;
  `KeyField.create(i)` gives the key annotation of index `i`.
- Declare every field before `build()`. Reference other types through the `Supplier`
  (`() -> Other.TYPE`) so that the order of class initialisation does not matter.
- `get` on an unset field returns `null`, not an exception: check `isSet` when the distinction matters.
- `set(arrayField, array)` stores the array as given: do not modify it afterwards.
- A field of another type on a Glob throws `InvalidParameter`.
