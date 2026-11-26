package org.globsframework.core.metamodel.impl;

import org.globsframework.core.metamodel.DummyObject;
import org.globsframework.core.metamodel.DummyObjectInner;
import org.globsframework.core.metamodel.DummyObjectWithInner;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.fields.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FieldTest {


    @Test
    void checkSwitchCaseCompile() {
        Field field = DummyObject.NAME;
        switch (field) {
            case BigDecimalArrayField bigDecimalArrayField -> {
            }
            case BigDecimalField bigDecimalField -> {
            }
            case BooleanArrayField booleanArrayField -> {
            }
            case BooleanField booleanField -> {
            }
            case BytesField bytesField -> {
            }
            case DateField dateField -> {
            }
            case DateTimeField dateTimeField -> {
            }
            case DoubleArrayField doubleArrayField -> {
            }
            case DoubleField doubleField -> {
            }
            case GlobArrayField<?> globArrayField -> {
            }
            case GlobArrayUnionField globArrayUnionField -> {
            }
            case GlobField<?> globField -> {
            }
            case GlobUnionField globUnionField -> {
            }
            case IntegerArrayField integerArrayField -> {
            }
            case IntegerField integerField -> {
            }
            case LongArrayField longArrayField -> {
            }
            case LongField longField -> {
            }
            case StringArrayField stringArrayField -> {
            }
            case StringField stringField -> {
            }
        }
    }

    @Test
    void declareFromKeepsEveryUnionTarget() {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Copy");
        GlobUnionField union = (GlobUnionField) builder.declareFrom("u", DummyObjectWithInner.VALUE_UNION);
        GlobArrayUnionField unionArray = (GlobArrayUnionField) builder.declareFrom("ua", DummyObjectWithInner.VALUES_UNION);
        builder.build();
        assertEquals(Set.of(DummyObjectInner.TYPE, DummyObject.TYPE), Set.copyOf(union.getTargetTypes()));
        assertEquals(Set.of(DummyObjectInner.TYPE, DummyObject.TYPE), Set.copyOf(unionArray.getTargetTypes()));
    }
}
