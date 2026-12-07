package com.quattrosalti.shared.security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quattrosalti.shared.dto.ApiResponse;
import com.quattrosalti.shared.security.annotations.IsChef;
import com.quattrosalti.shared.security.annotations.IsCook;
import com.quattrosalti.shared.security.annotations.IsManager;
import com.quattrosalti.shared.security.annotations.IsWaiter;

@RestController
@RequestMapping("/probe")
public class SecurityProbeController {

    @IsManager
    @GetMapping("/manager")
    public ApiResponse<String> manager() {
        return ApiResponse.ok("manager");
    }

    @IsChef
    @GetMapping("/chef")
    public ApiResponse<String> chef() {
        return ApiResponse.ok("chef");
    }

    @IsCook
    @GetMapping("/cook")
    public ApiResponse<String> cook() {
        return ApiResponse.ok("cook");
    }

    @IsWaiter
    @GetMapping("/waiter")
    public ApiResponse<String> waiter() {
        return ApiResponse.ok("waiter");
    }

}
