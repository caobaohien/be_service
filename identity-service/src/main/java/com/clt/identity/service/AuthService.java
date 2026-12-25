package com.clt.identity.service;

import com.clt.identity.entity.AppUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Use-case contract of the identity domain (transport-agnostic: gRPC today, anything tomorrow). */
public interface AuthService {

    record RegisterCommand(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                    message = "must be 8-72 chars with letters and digits") String password,
            @NotBlank String firstName,
            @NotBlank String lastName) {}

    record LoginCommand(@NotBlank String email, @NotBlank String password, boolean rememberMe, String deviceInfo) {}

    /** refreshToken is null when the user did not choose "remember me". */
    record AuthResult(String accessToken, long accessExpiresIn, String refreshToken, long refreshExpiresIn,
                      AppUser user) {}

    AppUser register(@Valid RegisterCommand command);

    AuthResult login(@Valid LoginCommand command);

    AuthResult refresh(String refreshToken);

    void logout(String refreshToken);
}
