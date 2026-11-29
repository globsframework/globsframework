package org.globsframework.core.metamodel;

import org.globsframework.core.metamodel.impl.DefaultGlobTypeBuilder;


/**
 * Entry point for declaring a {@link GlobType}.
 * <p>
 * The usual idiom is a holder class whose {@code static final} fields are assigned from the builder in a
 * static block, then {@link GlobTypeBuilder#build()}:
 * <pre>{@code
 * public class Person {
 *     public static final GlobType TYPE;
 *     public static final IntegerField ID;
 *     public static final StringField NAME;
 *     public static final GlobArrayField<?> ADDRESSES;
 *
 *     static {
 *         GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Person");
 *         ID = builder.declareIntegerField("id", KeyField.ZERO);   // key field, position 0
 *         NAME = builder.declareStringField("name");
 *         ADDRESSES = builder.declareGlobArrayField("addresses", () -> Address.TYPE);
 *         TYPE = builder.build();
 *     }
 * }
 *
 * MutableGlob person = Person.TYPE.instantiate().set(Person.ID, 1).set(Person.NAME, "Ada");
 * }</pre>
 * For a type built at run time, without a holder class, chain the {@code addXxxField} methods instead and
 * look fields up by name afterwards ({@code type.getField("name").asStringField()}).
 *
 * @see GlobTypeBuilder
 */
public class GlobTypeBuilderFactory {

    /**
     * Starts a new type.
     *
     * @param name the type name: it identifies the type in serialized forms (the {@code _kind} of JSON,
     *             table names in globs-sql, ...), so keep it stable
     * @return a builder; call {@link GlobTypeBuilder#build()} once every field is declared
     */
    public static GlobTypeBuilder create(String name) {
        return new DefaultGlobTypeBuilder(name);
    }
}
