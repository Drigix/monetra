package com.monetra.monetra.user.application.port.out;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.domain.model.Email;
import com.monetra.monetra.user.domain.model.User;
import com.monetra.monetra.user.domain.model.Username;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(UserId id);

    Optional<User> findByUsername(Username username);

    boolean existsByUsername(Username username);

    boolean existsByEmail(Email email);

    void delete(UserId id);
}
