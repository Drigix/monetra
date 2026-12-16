package com.monetra.monetra.user.application.port.in;

import com.monetra.monetra.shared.domain.model.UserId;
import com.monetra.monetra.user.application.query.UserView;
import com.monetra.monetra.user.domain.model.UserPreferences;

public interface UpdateUserPreferencesUseCase {

    UserView updatePreferences(UserId userId, UserPreferences preferences);
}
