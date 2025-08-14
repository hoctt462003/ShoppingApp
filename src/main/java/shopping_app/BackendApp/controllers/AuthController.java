package shopping_app.BackendApp.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import shopping_app.BackendApp.models.Role;
import shopping_app.BackendApp.payload.request.AdminRegisterRequest;
import shopping_app.BackendApp.payload.request.LoginRequest;
import shopping_app.BackendApp.payload.request.RegisterRequest;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.payload.response.JwtResponse;
import shopping_app.BackendApp.services.AuthService;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<DataResponse<?>> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(new DataResponse<>(true, jwtResponse, "Đăng nhập thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @PostMapping("/register")
    public ResponseEntity<DataResponse<?>> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            DataResponse messageResponse = authService.registerUser(registerRequest);
            return ResponseEntity.ok(messageResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @PostMapping("/admin/create-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataResponse<?>> createAdminUser(@Valid @RequestBody AdminRegisterRequest adminRegisterRequest) {
        try {
            DataResponse messageResponse = authService.createAdminUser(adminRegisterRequest);
            return ResponseEntity.ok(messageResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataResponse<?>> getAllRoles() {
        try {
            List<Role> roles = authService.getAllRoles();
            return ResponseEntity.ok(new DataResponse<>(true, roles, "Lấy danh sách role thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
}
