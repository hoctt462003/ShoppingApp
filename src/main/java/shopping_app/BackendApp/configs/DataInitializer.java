package shopping_app.BackendApp.configs;
import shopping_app.BackendApp.models.ERole;
import shopping_app.BackendApp.models.Role;
import shopping_app.BackendApp.models.User;
import shopping_app.BackendApp.repositories.RoleRepository;
import shopping_app.BackendApp.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner createDefaultAdmin() {
        return args -> {
            if (roleRepository.count() == 0) {
                Role adminRole = new Role();
                adminRole.setName(ERole.ROLE_ADMIN);
                roleRepository.save(adminRole);

                Role saleRole = new Role();
                saleRole.setName(ERole.ROLE_SALE);
                roleRepository.save(saleRole);

                Role customerRole = new Role();
                customerRole.setName(ERole.ROLE_CUSTOMER);
                roleRepository.save(customerRole);
            }

            if (userRepository.findByUsername("admin").isEmpty()) {
                Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                        .orElseThrow(() -> new RuntimeException("Error: Role Admin not found."));

                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);

                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setFullName("Admin");
                admin.setEmail("admin@shopping.com");
                admin.setRoles(roles);

                userRepository.save(admin);
                System.out.println("Tài khoản admin mặc định đã được tạo.");
            }
        };
    }
}

