package com.monetra.monetra.user.infrastructure.persistence.repository;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.port.out.UserRepository;
import com.monetra.monetra.user.domain.model.Email;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.Username;
import com.monetra.monetra.user.infrastructure.persistence.entity.Role;
import com.monetra.monetra.user.infrastructure.persistence.entity.UserEntity;
import com.monetra.monetra.user.infrastructure.persistence.mapper.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adapter of the {@link UserRepository} out port. Translates between the domain aggregate and the JPA entity,
 * so no JPA type leaves the infrastructure layer.
 */
@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository users;
    private final SpringDataRoleRepository roles;
    private final UserEntityMapper mapper;

    @Override
    public User save(User user) {
        // Update the existing entity in place, so data the domain does not model (roles, version) is kept
        UserEntity entity = users.findById(user.id().value())
                .orElseGet(() -> newEntity(user));
        mapper.copyToEntity(user, entity);
        return mapper.toDomain(users.save(entity));
    }

    @Override
    public Optional<User> findById(UserId id) {
        return users.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.findByUsername(username.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByUsername(Username username) {
        return users.existsByUsername(username.value());
    }

    @Override
    public boolean existsByEmail(Email email) {
        return users.existsByEmail(email.value());
    }

    @Override
    public void delete(UserId id) {
        users.deleteById(id.value());
    }

    private UserEntity newEntity(User user) {
        UserEntity entity = new UserEntity(user.id().value());
        Role defaultRole = roles.findByName(Role.DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Role " + Role.DEFAULT_ROLE + " is missing in the database"));
        entity.addRole(defaultRole);
        return entity;
    }
}
