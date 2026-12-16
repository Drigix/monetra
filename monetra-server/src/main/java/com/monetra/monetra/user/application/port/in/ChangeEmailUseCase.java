package com.monetra.monetra.user.application.port.in;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.query.UserView;

public interface ChangeEmailUseCase {

    /**
     * @param email new e-mail, or null to remove it
     */
    UserView changeEmail(UserId userId, String email);
}
