package io.cred0.core.scopes.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaScopeRepository extends JpaRepository<ScopeEntity, UUID> {

    List<ScopeEntity> findAllByOrderByNameAsc();

    boolean existsByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select scopeRecord from ScopeEntity scopeRecord where scopeRecord.id = :id")
    Optional<ScopeEntity> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select scopeRecord from ScopeEntity scopeRecord where scopeRecord.name = :name")
    Optional<ScopeEntity> findByNameForUpdate(@Param("name") String name);
}
