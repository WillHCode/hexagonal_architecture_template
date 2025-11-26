package dev.willhub.hexagonal_architecture_template.presentation.controllers;

import dev.willhub.hexagonal_architecture_template.presentation.requests.AuthenticationRequest;
import dev.willhub.hexagonal_architecture_template.presentation.requests.AuthenticationResponse;
import dev.willhub.hexagonal_architecture_template.port.in.AuthenticationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication
 * This is part of the hexagonal architecture - presentation layer (adapter)
 */
@RestController
@RequestMapping("/api/v1/authenticate")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationUseCase authenticationUseCase;

    @PostMapping
    public ResponseEntity<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {
        String token = authenticationUseCase.authenticate(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(AuthenticationResponse.builder().token(token).build());
    }
}

