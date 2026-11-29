package org.globsframework.core.model;

import org.globsframework.core.metamodel.GlobType;

import java.util.Set;

/**
 * Receives the changes of a {@link GlobRepository}; see there for when it is called.
 * <pre>{@code
 * repo.addChangeListener(new ChangeSetListener() {
 *     public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
 *         for (Key key : changeSet.getChanged(Item.TYPE)) { ... }   // created, updated or deleted
 *     }
 *
 *     public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
 *     }
 * });
 * }</pre>
 */
public interface ChangeSetListener {
    void globsChanged(ChangeSet changeSet, GlobRepository repository);

    void globsReset(GlobRepository repository, Set<GlobType> changedTypes);
}
