package edu.nuc.powerimsback.controller;

import edu.nuc.powerimsback.common.ApiResponse;
import edu.nuc.powerimsback.dto.LoginRequest;
import edu.nuc.powerimsback.service.AuthService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import edu.nuc.powerimsback.vo.LoginResponse;
import edu.nuc.powerimsback.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "登录")
    @AuditLog(module = "认证模块", businessType = "LOGIN")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("登录成功", authService.login(request));
    }

    @GetMapping("/user-info")
    @Operation(summary = "获取当前用户信息")
    public ApiResponse<UserInfoVO> currentUser() {
        return ApiResponse.success(authService.getCurrentUserInfo());
    }
}
