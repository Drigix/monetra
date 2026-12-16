package com.monetra.monetra.user.application.port.in;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.query.UserView;

public interface GetCurrentUserUseCase {

    UserView getCurrentUser(UserId userId);
}
