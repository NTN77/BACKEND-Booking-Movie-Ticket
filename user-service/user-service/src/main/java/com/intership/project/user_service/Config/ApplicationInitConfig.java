package com.intership.project.user_service.Config;

import com.intership.project.user_service.Model.Permission;
import com.intership.project.user_service.Model.Role;
import com.intership.project.user_service.Model.User;
import com.intership.project.user_service.Repository.PermissionRepository;
import com.intership.project.user_service.Repository.RoleRepository;
import com.intership.project.user_service.Repository.UserRepo;
import com.intership.project.user_service.Service.PermissionService;
import com.intership.project.user_service.Service.RoleService;
import com.intership.project.user_service.Service.UserService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationInitConfig {
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    PermissionRepository permissionRepository;
    //Dùng để khi chạy hệ thống sẽ tạo ra MainAdmin;

    @Bean
    ApplicationRunner applicationRunner (UserRepo userRepo){
        return args -> {
            Permission createTicket = Permission.builder()
                    .name("CREATE_TICKET")
                    .description("create movie ticket")
                    .build();
            Permission ticketList = Permission.builder()
                    .name("TICKET_LIST")
                    .description("Seen ticket list")
                    .build();
            Permission updateSystem = Permission.builder()
                    .name("UPDATE_SYSTEM")
                    .description("Update all role in system")
                    .build();
            Permission booking = Permission.builder()
                    .name("BOOKING_TICKET")
                    .description("Booking movie ticker by user")
                    .build();
            permissionRepository.save(createTicket);
            permissionRepository.save(ticketList);
            permissionRepository.save(updateSystem);
            permissionRepository.save(booking);

            Set<Permission> permissionsAdmin = new HashSet<>();
            permissionsAdmin.add(createTicket);
            permissionsAdmin.add(ticketList);
            permissionsAdmin.add(updateSystem);

            Set<Permission> permissionsUser = new HashSet<>();
            permissionsUser.add(booking);

            Role admin = Role.builder()
                    .name("ADMIN")
                    .description("System Manager")
                    .permissions(permissionsAdmin)
                    .build();
            Role user = Role.builder()
                    .name("USER")
                    .description("User")
                    .permissions(permissionsUser)
                    .build();
            roleRepository.save(admin);
            roleRepository.save(user);


            Set<Role> roles = new HashSet<>();
            roles.add(admin);
            roles.add(user);
            if(!userRepo.existsUserByName("Admin")) {
                User userAdmin = User.builder()
                        .email("admin@gmail.com")
                        .name("Admin")
                        .password(passwordEncoder.encode("admin"))
                        .role(roles)
                        .status(true)
                        .createAt(LocalDateTime.now())
                        .build();
                userRepo.save(userAdmin);
            }
        };
    }
}
