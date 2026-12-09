package com.library.model;

/**
 * Loan policy kept in one place so the menu, services, and tests stay in sync.
 */
public final class LibraryRules {
    public static final int LOAN_PERIOD_DAYS = 14;
    public static final double LATE_FEE_PER_DAY = 5.0;

    private LibraryRules() {
    }
}
