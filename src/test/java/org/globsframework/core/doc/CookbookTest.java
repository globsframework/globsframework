package org.globsframework.core.doc;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.annotations.Comment;
import org.globsframework.core.metamodel.annotations.EnumAnnotation;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.exceptions.InvalidParameter;
import org.globsframework.core.utils.exceptions.ItemAlreadyExists;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Executes the snippets and claims of {@code doc/cookbook.md}. When one of them changes, change the
 * other.
 */
public class CookbookTest {

    public static class Address {
        public static final GlobType TYPE;
        public static final StringField CITY;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Address");
            CITY = builder.declareStringField("city");
            TYPE = builder.build();
        }
    }

    public static class Person {
        public static final GlobType TYPE;
        public static final IntegerField ID;
        public static final StringField NAME;
        public static final DateField BIRTH_DATE;
        public static final StringArrayField TAGS;
        public static final GlobField<?> ADDRESS;
        public static final GlobArrayField<?> PREVIOUS;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Person");
            ID = builder.declareIntegerField("id", KeyField.ZERO);
            NAME = builder.declareStringField("name");
            BIRTH_DATE = builder.declareDateField("birthDate");
            TAGS = builder.declareStringArrayField("tags");
            ADDRESS = builder.declareGlobField("address", () -> Address.TYPE);
            PREVIOUS = builder.declareGlobArrayField("previous", () -> Address.TYPE);
            TYPE = builder.build();
        }
    }

    public static class Circle {
        public static final GlobType TYPE;
        public static final DoubleField RADIUS;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Circle");
            RADIUS = builder.declareDoubleField("radius");
            TYPE = builder.build();
        }
    }

    public static class Rect {
        public static final GlobType TYPE;
        public static final DoubleField WIDTH;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Rect");
            WIDTH = builder.declareDoubleField("width");
            TYPE = builder.build();
        }
    }

    public static class Drawing {
        public static final GlobType TYPE;
        public static final GlobUnionField MAIN;
        public static final GlobArrayUnionField SHAPES;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Drawing");
            @SuppressWarnings("unchecked")
            Supplier<GlobType>[] kinds = new Supplier[]{() -> Circle.TYPE, () -> Rect.TYPE};
            MAIN = builder.declareGlobUnionField("main", kinds);
            SHAPES = builder.declareGlobUnionArrayField("shapes", kinds);
            TYPE = builder.build();
        }
    }

    public static class Sensitive {
        public static final GlobType TYPE;
        public static final org.globsframework.core.model.Key UNIQUE_KEY;
        public static final Glob UNIQUE_GLOB;

        static {
            TYPE = GlobTypeBuilderFactory.create("Sensitive").build();
            UNIQUE_KEY = KeyBuilder.newEmptyKey(TYPE);
            UNIQUE_GLOB = TYPE.instantiate();
        }
    }

    public static class Item {
        public static final GlobType TYPE;
        public static final StringField SKU;
        public static final IntegerField QTY;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Item");
            SKU = builder.declareStringField("sku", KeyField.ZERO);
            QTY = builder.declareIntegerField("qty");
            TYPE = builder.build();
        }
    }

    public static class TreeNode {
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

    /** Key fields declared out of key order. */
    public static class Stock {
        public static final GlobType TYPE;
        public static final StringField SKU;
        public static final StringField WAREHOUSE;
        public static final IntegerField QTY;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Stock");
            SKU = builder.declareStringField("sku", KeyField.ONE);
            WAREHOUSE = builder.declareStringField("warehouse", KeyField.ZERO);
            QTY = builder.declareIntegerField("qty");
            TYPE = builder.build();
        }
    }

    @Test
    void recursiveType() {
        assertSame(TreeNode.TYPE, ((GlobArrayField<?>) TreeNode.CHILDREN).getTargetType());
        Glob tree = TreeNode.TYPE.instantiate().set(TreeNode.LABEL, "root")
                .set(TreeNode.CHILDREN, new Glob[]{TreeNode.TYPE.instantiate().set(TreeNode.LABEL, "leaf")});
        assertEquals("leaf", tree.get(TreeNode.CHILDREN)[0].get(TreeNode.LABEL));
    }

    @Test
    void compositeKeys() {
        Key position = KeyBuilder.newKey(Stock.WAREHOUSE, "w1", Stock.SKU, "a");
        Key same = KeyBuilder.create(Stock.TYPE).set(Stock.WAREHOUSE, "w1").set(Stock.SKU, "a").get();
        assertEquals(position, same);
        assertEquals(position, Stock.TYPE.instantiate().set(Stock.SKU, "a").set(Stock.WAREHOUSE, "w1").set(Stock.QTY, 3).getKey());
        assertArrayEquals(new Field[]{Stock.WAREHOUSE, Stock.SKU}, Stock.TYPE.getKeyFields());   // key order
        assertEquals(0, Stock.WAREHOUSE.getKeyIndex());
        assertTrue(Stock.SKU.isKeyField());
        assertFalse(Stock.QTY.isKeyField());

        GlobRepository repo = GlobRepositoryBuilder.createEmpty();
        repo.create(Stock.TYPE, FieldValue.value(Stock.WAREHOUSE, "w1"), FieldValue.value(Stock.SKU, "a"), FieldValue.value(Stock.QTY, 3));
        assertEquals(3, repo.find(position).get(Stock.QTY));
        assertNull(repo.find(KeyBuilder.newKey(Stock.WAREHOUSE, "w2", Stock.SKU, "a")));
    }

    @Test
    void genericCopyOfSetFields() {
        MutableGlob source = Person.TYPE.instantiate().set(Person.ID, 1).set(Person.NAME, null).set(Person.TAGS, new String[]{"x"});
        MutableGlob target = Person.TYPE.instantiate().set(Person.ID, 9).set(Person.NAME, "old").set(Person.BIRTH_DATE, java.time.LocalDate.of(2000, 1, 1));
        for (Field field : source.getType().getFields()) {
            if (source.isSet(field)) {
                target.setValue(field, source.getValue(field));
            }
        }
        assertEquals(1, target.get(Person.ID));
        assertTrue(target.isSet(Person.NAME) && target.isNull(Person.NAME));
        assertArrayEquals(new String[]{"x"}, target.get(Person.TAGS));
        assertEquals(java.time.LocalDate.of(2000, 1, 1), target.get(Person.BIRTH_DATE));   // not in source: kept
        assertSame(source.get(Person.TAGS), target.get(Person.TAGS));                          // setValue shares
        MutableGlob copy = source.duplicate();
        copy.get(Person.TAGS)[0] = "changed";
        assertEquals("x", source.get(Person.TAGS)[0]);                                        // duplicate does not

        List<Glob> annotations = new ArrayList<>();
        annotations.add(KeyField.create(0));
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Runtime");
        StringField key = builder.declareStringField("k", annotations.toArray(Glob[]::new));
        builder.build();
        assertTrue(key.isKeyField());
    }

    @Test
    void annotationLookups() {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Ticket");
        StringField id = builder.declareStringField("id", KeyField.ZERO);
        StringField priority = builder.declareStringField("priority", EnumAnnotation.create(new String[]{"low", "high"}));
        builder.build();
        assertEquals(List.of("KeyField"), id.streamAnnotations().map(a -> a.getType().getName()).toList());
        assertEquals(0, id.findAnnotation(KeyField.UNIQUE_KEY).get(KeyField.INDEX));
        assertArrayEquals(new String[]{"low", "high"}, EnumAnnotation.listEnums(priority).orElseThrow());
        assertTrue(EnumAnnotation.listEnums(id).isEmpty());
    }

    @Test
    void declareAType() {
        assertEquals("Person", Person.TYPE.getName());
        assertArrayEquals(new Field[]{Person.ID}, Person.TYPE.getKeyFields());
        assertSame(Address.TYPE, ((GlobArrayField<?>) Person.PREVIOUS).getTargetType());
        assertSame(Person.NAME, Person.TYPE.getField("name").asStringField());
        assertThrows(ItemNotFound.class, () -> Person.TYPE.getField("nope"));
        assertNull(Person.TYPE.findField("nope"));

        GlobType chained = GlobTypeBuilderFactory.create("Chained").addStringField("a").addIntegerField("b").build();
        assertEquals(2, chained.getFieldCount());
    }

    @Test
    void unions() {
        Glob circle = Circle.TYPE.instantiate().set(Circle.RADIUS, 1.0);
        Glob rect = Rect.TYPE.instantiate().set(Rect.WIDTH, 2.0);
        MutableGlob drawing = Drawing.TYPE.instantiate().set(Drawing.MAIN, rect).set(Drawing.SHAPES, new Glob[]{circle, rect});
        assertSame(Rect.TYPE, drawing.get(Drawing.MAIN).getType());
        assertSame(Circle.TYPE, drawing.get(Drawing.SHAPES)[0].getType());
        assertEquals(Set.of(Circle.TYPE, Rect.TYPE), new HashSet<>(Drawing.MAIN.getTargetTypes()));
    }

    @Test
    void createReadCopy() {
        MutableGlob p = Person.TYPE.instantiate()
                .set(Person.ID, 1)
                .set(Person.NAME, "Ada")
                .set(Person.PREVIOUS, new Glob[]{Address.TYPE.instantiate().set(Address.CITY, "Paris")});
        assertEquals("Ada", p.get(Person.NAME));
        assertEquals(1, p.get(Person.ID, 0));
        assertFalse(p.isSet(Person.BIRTH_DATE));
        assertNull(p.get(Person.BIRTH_DATE));
        p.set(Person.BIRTH_DATE, null);
        assertTrue(p.isSet(Person.BIRTH_DATE));
        assertTrue(p.isNull(Person.BIRTH_DATE));
        p.unset(Person.BIRTH_DATE);
        assertFalse(p.isSet(Person.BIRTH_DATE));
        assertEquals("Ada", p.getValue(Person.NAME));
        assertEquals(KeyBuilder.newKey(Person.TYPE, 1), p.getKey());

        MutableGlob copy = p.duplicate();
        copy.set(Person.NAME, "Bob");
        ((MutableGlob) copy.get(Person.PREVIOUS)[0]).set(Address.CITY, "Lyon");
        assertEquals("Ada", p.get(Person.NAME));
        assertEquals("Paris", p.get(Person.PREVIOUS)[0].get(Address.CITY));
        assertFalse(copy.isSet(Person.TAGS));
    }

    @Test
    void keys() {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Two");
        StringField a = builder.declareStringField("a", KeyField.ZERO);
        StringField b = builder.declareStringField("b", KeyField.ONE);
        GlobType two = builder.build();
        Key key2 = KeyBuilder.newKey(a, "x", b, "y");
        assertEquals("y", key2.get(b));
        assertEquals(key2, two.instantiate().set(a, "x").set(b, "y").getKey());
        assertThrows(InvalidParameter.class, () -> KeyBuilder.newKey(two, "x"));
        assertEquals(1, KeyBuilder.newKey(Person.TYPE, 1).get(Person.ID));
    }

    @Test
    void genericCode() {
        MutableGlob glob = Person.TYPE.instantiate().set(Person.ID, 2).set(Person.TAGS, new String[]{"a"})
                .set(Person.ADDRESS, Address.TYPE.instantiate().set(Address.CITY, "Lyon"));
        List<String> names = new ArrayList<>();
        for (Field field : glob.getType().getFields()) {
            if (!glob.isSet(field)) continue;
            Object value = glob.getValue(field);
            Object converted = value == null ? null : switch (field) {
                case GlobField<?> f -> ((Glob) value).get(Address.CITY);
                case GlobUnionField f -> ((Glob) value).getType().getName();
                case StringArrayField f -> Arrays.asList((String[]) value);
                default -> value;
            };
            names.add(field.getName() + "=" + converted);
        }
        assertEquals(List.of("id=2", "tags=[a]", "address=Lyon"), names);

        glob.set(Person.TAGS, null);
        Object value = glob.getValue(Person.TAGS);
        Object converted = value == null ? null : Arrays.asList((String[]) value);
        assertNull(converted);
        glob.set(Person.TAGS, new String[]{null});
        assertEquals(Collections.singletonList(null), Arrays.asList(glob.get(Person.TAGS)));

        List<String> visited = new ArrayList<>();
        glob.safeAccept(new FieldValueVisitor.AbstractFieldValueVisitor() {
            public void visitInteger(IntegerField field, Integer value) {
                visited.add(field.getName());
            }
        });
        assertEquals(List.of("id"), visited);
    }

    @Test
    void annotations() {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Account");
        StringField password = builder.declareStringField("password", Sensitive.UNIQUE_GLOB, Comment.create("hashed"));
        StringField login = builder.declareStringField("login");
        GlobType account = builder.build();
        assertTrue(password.hasAnnotation(Sensitive.UNIQUE_KEY));
        assertFalse(login.hasAnnotation(Sensitive.UNIQUE_KEY));
        assertEquals("hashed", password.findAnnotation(Comment.UNIQUE_KEY).get(Comment.VALUE));
        assertNull(login.findAnnotation(Comment.UNIQUE_KEY));
        assertThrows(ItemNotFound.class, () -> login.getAnnotation(Comment.UNIQUE_KEY));
        assertEquals(List.of(password), new ArrayList<>(account.getFieldsWithAnnotation(Sensitive.UNIQUE_KEY)));
    }

    @Test
    void repository() {
        GlobRepository repo = GlobRepositoryBuilder.createEmpty();
        List<String> events = new ArrayList<>();
        repo.addChangeListener(new ChangeSetListener() {
            public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
                events.add("c" + changeSet.getCreated(Item.TYPE).size()
                           + "u" + changeSet.getUpdated(Item.TYPE).size()
                           + "d" + changeSet.getDeleted(Item.TYPE).size()
                           + "any" + changeSet.getChanged(Item.TYPE).size());
            }

            public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
                events.add("reset");
            }
        });

        repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a"), FieldValue.value(Item.QTY, 2));
        repo.create(Item.TYPE.instantiate().set(Item.SKU, "b").set(Item.QTY, 1));
        Glob item = repo.find(KeyBuilder.newKey(Item.TYPE, "a"));
        assertEquals(2, item.get(Item.QTY));
        assertNull(repo.find(KeyBuilder.newKey(Item.TYPE, "zz")));
        assertThrows(ItemNotFound.class, () -> repo.get(KeyBuilder.newKey(Item.TYPE, "zz")));
        assertThrows(ItemAlreadyExists.class, () -> repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a")));
        assertThrows(ItemNotFound.class, () -> repo.update(KeyBuilder.newKey(Item.TYPE, "zz"), Item.QTY, 1));
        assertThrows(ItemNotFound.class, () -> repo.delete(KeyBuilder.newKey(Item.TYPE, "zz")));
        repo.update(item.getKey(), Item.QTY, 5);
        repo.update(item.getKey(), new FieldValue(Item.QTY, 6));
        repo.update(item.getKey(), Item.QTY, 6);          // same value: no notification
        repo.delete(item.getKey());
        assertEquals(1, repo.getAll(Item.TYPE).size());
        assertEquals(List.of("c1u0d0any1", "c1u0d0any1", "c0u1d0any1", "c0u1d0any1", "c0u0d1any1"), events);

        events.clear();
        repo.startChangeSet();
        repo.create(Item.TYPE, FieldValue.value(Item.SKU, "c"));
        repo.create(Item.TYPE, FieldValue.value(Item.SKU, "d"));
        repo.completeChangeSet();
        assertEquals(List.of("c2u0d0any2"), events);

        events.clear();
        repo.reset(List.of(), Item.TYPE);
        assertEquals(List.of("reset"), events);
    }

    @Test
    void triggersAndIds() {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Auto");
        IntegerField id = builder.declareIntegerField("id", KeyField.ZERO);
        GlobType auto = builder.build();
        GlobRepository repo = GlobRepositoryBuilder.createEmpty();

        MutableGlob glob = auto.instantiate();
        repo.create(glob);
        assertNotNull(glob.get(id));

        List<Integer> seen = new ArrayList<>();
        repo.addTrigger(new ChangeSetListener() {
            public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
                if (repository.find(KeyBuilder.newKey(auto, -1)) == null) {
                    repository.create(auto, FieldValue.value(id, -1));
                }
            }

            public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
            }
        });
        repo.addChangeListener(new ChangeSetListener() {
            public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
                seen.add(changeSet.getCreated(auto).size());
            }

            public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
            }
        });
        repo.create(auto, FieldValue.value(id, 1));
        assertEquals(List.of(2), seen);
    }

    @Test
    void pitfalls() {
        String[] tags = {"x"};
        MutableGlob p = Person.TYPE.instantiate().set(Person.TAGS, tags);
        tags[0] = "changed";
        assertEquals("changed", p.get(Person.TAGS)[0]);
        assertThrows(InvalidParameter.class, () -> p.get(Address.CITY));
    }
}
