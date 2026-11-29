package org.globsframework.core.metamodel.annotations;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.impl.DefaultGlobModel;

/**
 * The annotation types of core, as a model that resolves them by name.
 * <p>
 * Rebuilding a type from a serialized description needs to resolve the annotation types it mentions.
 * Pass {@code AllCoreAnnotations.MODEL::findType} as the {@link org.globsframework.core.metamodel.GlobTypeResolver}
 * (or a resolver that falls back to it), otherwise annotations such as {@link KeyField} are not recreated
 * and the rebuilt type has no key:
 * <pre>{@code
 * GlobType type = GSonUtils.decodeGlobType(json, AllCoreAnnotations.MODEL::findType, false);
 * }</pre>
 * Each module has its own list (for instance {@code AllJsonAnnotations} in globs-gson); a new core
 * annotation must be added here.
 */
public class AllCoreAnnotations {
    static final public GlobModel MODEL =
            new DefaultGlobModel(AutoIncrement.TYPE,
                    ContainmentLink.TYPE, DefaultBoolean.TYPE,
                    DefaultDouble.TYPE,
                    DefaultInteger.TYPE, DefaultLong.TYPE,
                    DefaultString.TYPE, DoublePrecision.TYPE,
                    FieldName.TYPE, KeyField.TYPE,
                    EnumAnnotation.TYPE,
                    MaxSize.TYPE, MultiLineText.TYPE,
                    IgnoredAnnotation.TYPE,
                    Comment.TYPE,
                    NamingField.TYPE, Required.TYPE,
                    NotUniqueIndex.TYPE, FunctionalFieldOrder.TYPE,
                    ArraySize.TYPE);
}
