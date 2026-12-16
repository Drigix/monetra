package com.monetra.monetra.user.api.mapper;

import com.monetra.monetra.user.api.dto.TokenResponse;
import com.monetra.monetra.user.api.dto.UserResponse;
import com.monetra.monetra.user.application.port.in.AuthTokens;
import com.monetra.monetra.user.application.query.UserView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserApiMapper {

    UserResponse toResponse(UserView view);

    @Mapping(target = "tokenType", constant = "Bearer")
    TokenResponse toResponse(AuthTokens tokens);
}
