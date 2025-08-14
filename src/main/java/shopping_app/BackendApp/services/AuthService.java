package shopping_app.BackendApp.services;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import shopping_app.BackendApp.models.ERole;
import shopping_app.BackendApp.models.Role;
import shopping_app.BackendApp.models.User;
import shopping_app.BackendApp.payload.request.AdminRegisterRequest;
import shopping_app.BackendApp.payload.request.LoginRequest;
import shopping_app.BackendApp.payload.request.RegisterRequest;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.payload.response.JwtResponse;
import shopping_app.BackendApp.repositories.RoleRepository;
import shopping_app.BackendApp.repositories.UserRepository;
import shopping_app.BackendApp.utils.JwtUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(AuthenticationManager authenticationManager, JwtUtils jwtUtils, UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );


        SecurityContextHolder.getContext().setAuthentication(authentication);


        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), roles);
    }
    public DataResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Lỗi: Tên người dùng đã tồn tại!");
        }

        User user = new User(
                registerRequest.getUsername(),
                passwordEncoder.encode(registerRequest.getPassword())
        );

        Set<Role> roles = new HashSet<>();
        Role customerRole = roleRepository.findByName(ERole.ROLE_CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy role CUSTOMER!"));
        roles.add(customerRole);

        user.setRoles(roles);
        userRepository.save(user);

        return new DataResponse(true,user,"Đăng ký tài khoản thành công");
    }
    public DataResponse createAdminUser(AdminRegisterRequest adminRegisterRequest) {
        if (userRepository.existsByUsername(adminRegisterRequest.getUsername())) {
            throw new RuntimeException("Lỗi: Tên người dùng đã tồn tại!");
        }

        User user = new User(
                adminRegisterRequest.getUsername(),
                passwordEncoder.encode(adminRegisterRequest.getPassword())
        );

        Set<String> strRoles = adminRegisterRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            throw new RuntimeException("Lỗi: Role không được để trống!");
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy role ADMIN!"));
                        roles.add(adminRole);
                        break;
                    case "sale":
                        Role saleRole = roleRepository.findByName(ERole.ROLE_SALE)
                                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy role SALE!"));
                        roles.add(saleRole);
                        break;
                    case "customer":
                        Role customerRole = roleRepository.findByName(ERole.ROLE_CUSTOMER)
                                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy role CUSTOMER!"));
                        roles.add(customerRole);
                        break;
                    default:
                        throw new RuntimeException("Lỗi: Role không hợp lệ!");
                }
            });
        }

        user.setRoles(roles);
        userRepository.save(user);

        return new DataResponse(true,user,"Người dùng " + user.getUsername() + " đã được tạo thành công với các roles: " + roles.stream().map(r -> r.getName().toString()).collect(Collectors.joining(", ")));
    }
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
}
