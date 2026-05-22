package com.enterprise.userservice.repository;

import com.enterprise.userservice.entity.User;
import com.enterprise.userservice.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * UserRepository — Data access layer
 *
 * JpaRepository<User, UUID>:
 * → User: The entity type
 * → UUID: The primary key type
 *
 * By extending JpaRepository, you AUTOMATICALLY get:
 * - save(entity), saveAll(list)
 * - findById(id), findAll()
 * - deleteById(id), delete(entity)
 * - count(), existsById(id)
 * - Pagination: findAll(Pageable)
 *
 * Zero implementation needed — Spring Data JPA generates it at runtime.
 *
 * WHY @Repository even though Spring Data detects it automatically?
 * 1. Documents intent — this IS a repository
 * 2. Enables Spring's exception translation
 *    (SQL exceptions → Spring DataAccessException hierarchy)
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Spring Data JPA Query Derivation:
     * Method name → SQL query generated automatically
     *
     * findByEmail → SELECT * FROM users WHERE email = ?
     * Returns Optional — forces caller to handle "not found" case explicitly
     * WHY Optional? Null-safe — no NullPointerException surprises
     */
    Optional<User> findByEmail(String email);

    /**
     * existsByEmail → SELECT COUNT(*) > 0 FROM users WHERE email = ?
     * WHY use exists instead of findByEmail for duplicate check?
     * More efficient — DB only checks existence, doesn't fetch full row
     */
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * findByStatus → SELECT * FROM users WHERE status = ?
     * WHY return List? Multiple users can have same status
     */
    List<User> findByStatus(UserStatus status);

    /**
     * Custom JPQL query — when derived methods aren't expressive enough
     *
     * @Query with JPQL (Java Persistence Query Language):
     * Uses entity/field NAMES, not table/column names
     * → 'u.firstName' not 'first_name'
     *
     * WHY JPQL over native SQL?
     * Database-agnostic — switch from PostgreSQL to MySQL without changing queries
     * Though for complex queries, native SQL is fine with nativeQuery = true
     */
    @Query("SELECT u FROM User u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<User> searchUsers(@Param("searchTerm") String searchTerm);

    /**
     * Soft delete implementation — sets status to DELETED instead of removing
     *
     * @Modifying: Required for UPDATE/DELETE queries
     * @Transactional: Required with @Modifying
     *
     * WHY soft delete?
     * - Audit trail preserved
     * - Foreign key constraints in other services still valid
     * - Data recovery possible
     * - GDPR: Separate "erase" process can run later
     */
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id = :id")
    int updateUserStatus(@Param("id") UUID id, @Param("status") UserStatus status);
}
