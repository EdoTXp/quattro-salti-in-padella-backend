package com.quattrosalti.shared.exception;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quattrosalti.shared.dto.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/probe/errors")
public class ExceptionProbeController {

    public record ProbeRequest(@NotBlank String name) {
    }

    @GetMapping("/invalid-credentials")
    public ApiResponse<String> invalidCredentials() {
        throw new InvalidCredentialsException();
    }

    @GetMapping("/boom")
    public ApiResponse<String> boom() {
        throw new IllegalStateException("secret-detail");
    }

    @PostMapping("/validate")
    public ApiResponse<String> validate(
            @Valid @RequestBody ProbeRequest request) {
        return ApiResponse.ok(request.name());
    }
}
