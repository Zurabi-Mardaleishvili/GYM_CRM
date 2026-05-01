package edu.epam.rd.autotasks.gymcrm.controller;

import edu.epam.rd.autotasks.gymcrm.dto.auth.ChangePasswordRequestDto;
import edu.epam.rd.autotasks.gymcrm.dto.auth.CredentialsDto;
import edu.epam.rd.autotasks.gymcrm.dto.auth.JwtDto;
import edu.epam.rd.autotasks.gymcrm.exception.ApiException;
import edu.epam.rd.autotasks.gymcrm.exception.InvalidCredentialsException;
import edu.epam.rd.autotasks.gymcrm.service.JwtService;
import edu.epam.rd.autotasks.gymcrm.service.LoginAttemptService;
import edu.epam.rd.autotasks.gymcrm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "user authentication and password change")
public class AuthController {

    private final UserService userService;
    private final LoginAttemptService loginAttemptService;
    private final JwtService jwtService;

    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/login")
    @Operation(
            summary = "User Login",
            description = "Authenticates the user and returns a JWT token."
    )
    public ResponseEntity<JwtDto> login(@RequestBody @Valid CredentialsDto request) {
        if (loginAttemptService.isBlocked(request.username()))
            // Throw ApiException with 403
            throw new ApiException(
                    "ATTEMPT_LIMIT_REACHED", "User is temporarily blocked due to multiple failed login attempts", HttpStatus.FORBIDDEN
            );

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (Exception e) {
            // record authentication failure
            loginAttemptService.loginFailed(request.username());
            throw new InvalidCredentialsException();
        }

        // record success
        loginAttemptService.loginSucceeded(request.username());

        // Authenticate and return token
        UserDetails user = userDetailsService.loadUserByUsername(request.username());

        return ResponseEntity.ok(new JwtDto(jwtService.generateToken(user)));
    }

    @PutMapping("/change-password")
    @Operation(
            summary = "Change Password",
            description = "Allows the user to change their password after authentication."
    )
    public ResponseEntity<Void> changePassword(@RequestBody @Valid ChangePasswordRequestDto request, Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InvalidCredentialsException();
        }

        String username = authentication.getName();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.password())
            );
        } catch (AuthenticationException ex) {
            throw new InvalidCredentialsException();
        }

        userService.updatePassword(username, request.newPassword());
        return ResponseEntity.ok().build();
    }
}
