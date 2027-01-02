package io.cred0.core.clients.persistence;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaRegisteredClientEntityRepository extends JpaRepository<RegisteredClientEntity, String> {

    Optional<RegisteredClientEntity> findByClientId(String clientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select client from RegisteredClientEntity client where client.id = :id")
    Optional<RegisteredClientEntity> findByIdForUpdate(@Param("id") String id);

    @Query("select client.scopes from RegisteredClientEntity client")
    List<String> findPersistedScopes();
}
