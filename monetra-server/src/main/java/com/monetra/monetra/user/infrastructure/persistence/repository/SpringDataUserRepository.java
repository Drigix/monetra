package com.monetra.monetra.user.infrastructure.persistence.repository;

import com.monetra.monetra.user.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data access to {@link UserEntity}. Used only by {@link UserRepositoryAdapter}.
 */
public interface SpringDataUserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
