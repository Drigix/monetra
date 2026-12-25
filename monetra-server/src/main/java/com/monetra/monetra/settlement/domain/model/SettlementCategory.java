package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.settlement.domain.exception.SettlementCategoryReadOnlyException;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;
import java.util.Optional;

/**
 * Settlement category aggregate root: a label used to group incomes and expenses, e.g. in reports.
 * <p>
 * Invariants:
 * <ul>
 *     <li>a category is either a system one (has a code, no owner) or a user one (has an owner, no code),</li>
 *     <li>the id of a system category is the id of its {@link SystemSettlementCategory},</li>
 *     <li>system categories are shared by all users and cannot be changed.</li>
 * </ul>
 */
public class SettlementCategory {

    private final SettlementCategoryId id;
    private final UserId ownerId;
    private final SystemSettlementCategory code;
    private SettlementCategoryName name;
    private SettlementCategoryDescription description;
    private SettlementCategoryIcon icon;

    private SettlementCategory(SettlementCategoryId id,
                               UserId ownerId,
                               SystemSettlementCategory code,
                               SettlementCategoryName name,
                               SettlementCategoryDescription description,
                               SettlementCategoryIcon icon) {
        this.id = Objects.requireNonNull(id, "id");
        if ((ownerId == null) == (code == null)) {
            throw new IllegalArgumentException("Category must have either an owner or a system code");
        }
        if (code != null && !code.id().equals(id)) {
            throw new IllegalArgumentException("System category " + code + " must have id " + code.id());
        }
        this.ownerId = ownerId;
        this.code = code;
        this.name = Objects.requireNonNull(name, "name");
        this.description = description;
        this.icon = Objects.requireNonNull(icon, "icon");
    }

    /**
     * Creates a new category of a user. {@code description} is optional.
     */
    public static SettlementCategory create(UserId ownerId,
                                            SettlementCategoryName name,
                                            SettlementCategoryDescription description,
                                            SettlementCategoryIcon icon) {
        Objects.requireNonNull(ownerId, "ownerId");
        return new SettlementCategory(SettlementCategoryId.newId(), ownerId, null, name, description, icon);
    }

    /**
     * Rebuilds an existing category, e.g. from persistence.
     */
    public static SettlementCategory restore(SettlementCategoryId id,
                                             UserId ownerId,
                                             SystemSettlementCategory code,
                                             SettlementCategoryName name,
                                             SettlementCategoryDescription description,
                                             SettlementCategoryIcon icon) {
        return new SettlementCategory(id, ownerId, code, name, description, icon);
    }

    public void revise(SettlementCategoryName newName,
                       SettlementCategoryDescription newDescription,
                       SettlementCategoryIcon newIcon) {
        ensureEditable();
        Objects.requireNonNull(newName, "newName");
        Objects.requireNonNull(newIcon, "newIcon");
        this.name = newName;
        this.description = newDescription;
        this.icon = newIcon;
    }

    /**
     * Throws when the category is a system one. Call it also before deleting.
     */
    public void ensureEditable() {
        if (isSystem()) {
            throw new SettlementCategoryReadOnlyException(code);
        }
    }

    public boolean isSystem() {
        return code != null;
    }

    /**
     * Whether the user may assign this category to their entries: a system one or their own.
     */
    public boolean isAvailableTo(UserId userId) {
        return isSystem() || ownerId.equals(userId);
    }

    public SettlementCategoryId id() {
        return id;
    }

    public Optional<UserId> ownerId() {
        return Optional.ofNullable(ownerId);
    }

    public Optional<SystemSettlementCategory> code() {
        return Optional.ofNullable(code);
    }

    public SettlementCategoryName name() {
        return name;
    }

    public Optional<SettlementCategoryDescription> description() {
        return Optional.ofNullable(description);
    }

    public SettlementCategoryIcon icon() {
        return icon;
    }

    /**
     * Aggregates are equal when they have the same identity.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof SettlementCategory other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
