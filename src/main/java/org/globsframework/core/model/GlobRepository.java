package org.globsframework.core.model;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.model.repository.GlobIdGenerator;
import org.globsframework.core.utils.exceptions.*;

import java.util.Collection;
import java.util.function.Predicate;

/**
 * An in-memory store of Globs of any types, indexed by {@link Key}, which notifies listeners of every
 * change. Create one with {@link GlobRepositoryBuilder#createEmpty()}.
 * <pre>{@code
 * GlobRepository repo = GlobRepositoryBuilder.createEmpty();
 * repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a"), FieldValue.value(Item.QTY, 2));
 * Glob item = repo.find(KeyBuilder.newKey(Item.TYPE, "a"));   // null if absent
 * repo.update(item.getKey(), Item.QTY, 5);
 * repo.delete(item.getKey());
 * }</pre>
 * <b>Notifications.</b> Change listeners ({@link #addChangeListener}) receive a {@link ChangeSet}:
 * <ul>
 * <li>outside a change set, after <em>each</em> {@code create}, {@code update} or {@code delete}, with a
 *     change set holding that one change; an update that sets the value a field already has is not a
 *     change and notifies nothing;</li>
 * <li>between {@link #startChangeSet()} and {@link #completeChangeSet()}, once, when the outermost
 *     {@code completeChangeSet} is called, with every change made in between (calls nest);</li>
 * <li>after {@link #reset}, through {@link ChangeSetListener#globsReset} instead of {@code globsChanged}.</li>
 * </ul>
 * Triggers ({@link #addTrigger}) are called before the change listeners and may themselves modify the
 * repository; their changes are part of what the listeners receive.
 * <p>
 * Not thread-safe.
 * <p>
 * Executed examples (cookbook): <a href="https://raw.githubusercontent.com/globsframework/globsframework/main/doc/cookbook.md">globsframework/doc/cookbook.md</a>
 * on GitHub — also bundled in this jar and in its {@code -sources.jar} under {@code META-INF/globs/cookbook.md}.
 */
public interface GlobRepository extends ReadOnlyGlobRepository {

    /**
     * Inserts a Glob. When the type has a single integer key field left null, the repository assigns it from
     * its {@link GlobIdGenerator} and writes it into the Glob, which must then be mutable.
     *
     * @throws org.globsframework.core.utils.exceptions.ItemAlreadyExists if a Glob with the same key exists
     */
    void create(Glob glob);

    /**
     * Creates a Glob of {@code type} from the given values, including the key fields, and inserts it.
     *
     * @return the inserted Glob
     * @throws ItemAlreadyExists if a Glob with the same key exists
     */
    Glob create(GlobType type, FieldValue... values)
            throws MissingInfo, ItemAlreadyExists;

    // todo
//  Glob create(GlobType type, FieldValues values)
//     throws MissingInfo, ItemAlreadyExists;

    Glob create(Key key, FieldValue... values)
            throws ItemAlreadyExists;

    Glob findOrCreate(Key key, FieldValue... valuesForCreate)
            throws MissingInfo;

    void update(Glob glob, Field field, Object newValue)
            throws ItemNotFound;

    /**
     * Sets one field of the Glob with that key. Listeners are notified only if the value actually changes.
     *
     * @throws ItemNotFound if there is no Glob with that key
     */
    void update(Key key, Field field, Object newValue)
            throws ItemNotFound;

    void update(Glob glob, FieldValue... values)
            throws ItemNotFound;

    void update(Key key, FieldValue... values)
            throws ItemNotFound;

    void setTarget(Key source, Link link, Key target)
            throws ItemNotFound;

    void delete(Glob glob)
            throws ItemNotFound, OperationDenied;

    /**
     * @throws ItemNotFound if there is no Glob with that key: check with {@code find} first when absence is
     *         expected
     */
    void delete(Key key)
            throws ItemNotFound, OperationDenied;

    void delete(Collection<Key> keys)
            throws ItemNotFound, OperationDenied;

    void deleteGlobs(Collection<Glob> list)
            throws OperationDenied;

    void delete(GlobType type, Predicate<Glob> matcher)
            throws OperationDenied;

    void deleteAll(GlobType... types)
            throws OperationDenied;

    /**
     * Replaces all the globs of given types with those of the provided list.
     * If no types are given, all globs will be replaced.
     * A {@link ChangeSetListener#globsReset(GlobRepository, java.util.Set)} notification
     * is sent after the reset is performed.
     */
    void reset(Collection<Glob> newGlobs, GlobType... changedTypes);

    void apply(ChangeSet changeSet) throws InvalidParameter;

    void addTriggerAtFirst(ChangeSetListener listener);

    /**
     * Adds a listener called before the change listeners, which may modify the repository in reaction (to
     * maintain derived values, for instance). See the class comment.
     */
    void addTrigger(ChangeSetListener listener);

    void removeTrigger(ChangeSetListener listener);

    /**
     * Adds a listener notified after each change, or after each change set. See the class comment.
     */
    void addChangeListener(ChangeSetListener listener);

    void removeChangeListener(ChangeSetListener listener);

    /**
     * Starts grouping changes: listeners are not notified until the matching {@link #completeChangeSet()}.
     * Calls nest; only the outermost {@code completeChangeSet} notifies.
     */
    void startChangeSet();

    /**
     * Ends a group started by {@link #startChangeSet()}; the outermost call runs the triggers and then
     * notifies the change listeners once with every change of the group.
     */
    void completeChangeSet();

    void completeChangeSetWithoutTriggers();

    GlobIdGenerator getIdGenerator();

    interface InvokeAction {
        void run();
    }

    void invokeAfterChangeSet(InvokeAction action);
}
