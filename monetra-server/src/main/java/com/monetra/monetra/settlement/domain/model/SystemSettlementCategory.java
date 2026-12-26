package com.monetra.monetra.settlement.domain.model;

/**
 * Categories shared by all users. Name, description and icon are stored in the database.
 * Each one has a fixed id, equal to the id of its database row, so it can be assigned to a {@link Settlement}
 * without a lookup. Never change an id that is already in use.
 */
public enum SystemSettlementCategory {
    /** Realized profit or loss of a sold investment. */
    MARKET("5f0c7a3e-2b1d-4c86-9a47-1d3e8b6f2c10"),
    /** Salary from a job. */
    JOB_SALARY("8c2e4d17-6a3f-4b95-b0d8-7f1a9e5c3b24"),
    /** Everyday food shopping. */
    GROCERIES("06d4da1b-d43b-4783-8306-7fdc004c345f"),
    /** Restaurants and food delivery. */
    EATING_OUT("9cfd130c-5c5f-4530-8cb7-10a8d70e9e28"),
    /** Electronic devices and accessories. */
    ELECTRONICS("45b89483-d6fb-47ca-b6e1-fac6d07e63b2"),
    /** Recurring services. */
    SUBSCRIPTION("7fb9da52-730d-47ea-abb5-b426da21e938"),
    /** Taxes and tax refunds. */
    TAX("6e6a88c0-54f6-4dbb-b813-914e13f4e905"),
    /** Hygiene products and cosmetics. */
    HYGIENE("198ae6e8-0644-48e1-9b1f-c227c20ff504"),
    /** Clothes and shoes. */
    CLOTHES("fec8a8d3-5be5-4117-9977-c9a566941535"),
    /** Sport activities and equipment. */
    SPORT("816eb800-f7b8-40da-9e0d-8236c47dd9cc"),
    /** Loans and purchases paid in installments. */
    LOAN("d7948016-9542-45be-8d88-5c2590f4ee8a"),
    /** Dietary supplements and vitamins. */
    SUPPLEMENTS("8af9f60e-44c0-4a25-9f82-3f88d9a33470"),
    /** Doctors, physiotherapy, medicines and glasses. */
    HEALTH("fa03e049-5024-437d-883e-79116eca2908"),
    /** Cinema, games and books. */
    ENTERTAINMENT("11cf687b-9998-409c-989d-c1b881774483"),
    /** Tickets, fuel and trips. */
    TRANSPORT("5f3d1c75-ffc2-4274-a610-f759855e79db"),
    /** Chosen by the user when nothing else fits; not the same as no category. */
    OTHER("847bcb13-bdfe-46ae-9589-95a6a5f7a302");

    private final SettlementCategoryId id;

    SystemSettlementCategory(String id) {
        this.id = SettlementCategoryId.of(id);
    }

    public SettlementCategoryId id() {
        return id;
    }

    /**
     * @return the system category with the given id, or {@code null} when the id belongs to a category of a user
     */
    public static SystemSettlementCategory fromId(SettlementCategoryId id) {
        for (SystemSettlementCategory category : values()) {
            if (category.id.equals(id)) {
                return category;
            }
        }
        return null;
    }
}
