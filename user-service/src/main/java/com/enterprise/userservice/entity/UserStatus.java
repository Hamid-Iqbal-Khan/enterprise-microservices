package com.enterprise.userservice.entity;

/**
 * UserStatus Enum — Represents lifecycle states of a user account
 *
 * WHY enums for status?
 * Strings like "active", "Active", "ACTIVE" cause bugs.
 * Enums enforce compile-time type safety — invalid status is impossible.
 *
 * Enterprise pattern: Never hard-delete users.
 * Use soft-delete by setting status = DELETED.
 * WHY? Audit trails, legal compliance (GDPR right-to-erasure is different
 * from operational deletion), referential integrity in other services.
 */
public enum UserStatus {
    ACTIVE,      // Normal, can login and use the system
    INACTIVE,    // Account exists but disabled by admin
    SUSPENDED,   // Temporarily blocked (e.g., suspicious activity)
    DELETED      // Soft-deleted — not shown in normal queries
}
