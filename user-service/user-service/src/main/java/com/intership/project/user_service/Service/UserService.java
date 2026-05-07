package com.intership.project.user_service.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.project.user_service.DTO.Reponse.UpdateRoleUserResponse;
import com.intership.project.user_service.DTO.Reponse.UserResponse;
import com.intership.project.user_service.DTO.Resquest.BookingDTO;
import com.intership.project.user_service.DTO.Resquest.SignInRequest;
import com.intership.project.user_service.Error.AppException;
import com.intership.project.user_service.Error.ErrorCode;
import com.intership.project.user_service.Model.Permission;
import com.intership.project.user_service.Model.Role;
import com.intership.project.user_service.Model.User;
import com.intership.project.user_service.Repository.PermissionRepository;
import com.intership.project.user_service.Repository.RoleRepository;
import com.intership.project.user_service.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PermissionRepository permissionRepository;

    ObjectMapper objectMapper = new ObjectMapper();

    //Add Role
    public UpdateRoleUserResponse addRole(Long idUser , String roleName){
        if(!roleRepository.existsRoleByName(roleName)) throw new AppException(ErrorCode.ROLE_NOT_EXIST);
        if(!userRepo.existsUserById(idUser)) throw new AppException(ErrorCode.USER_NOT_EXIST);
        User u = userRepo.findUserById(idUser);
        Set<Role> roles = u.getRole();
        roles.add(roleRepository.findRoleByName(roleName));
        u.setRole(roles);
        userRepo.save(u);
        return UpdateRoleUserResponse.builder()
                .email(u.getEmail())
                .name(u.getName())
                .role(u.getRole())
                .build();
    }
    //delete Role
    public UpdateRoleUserResponse removeRole(Long idUser , String roleName){
        if(!roleRepository.existsRoleByName(roleName)) throw new AppException(ErrorCode.ROLE_NOT_EXIST);
        if(!userRepo.existsUserById(idUser)) throw new AppException(ErrorCode.USER_NOT_EXIST);
        User u = userRepo.findUserById(idUser);
        Set<Role> roles = u.getRole();
        roles.remove(roleRepository.findRoleByName(roleName));
        u.setRole(roles);
        userRepo.save(u);
        return UpdateRoleUserResponse.builder()
                .email(u.getEmail())
                .name(u.getName())
                .role(u.getRole())
                .build();
    }
//Thêm người dùng
    public UserResponse addUser(SignInRequest user) {
        if(userRepo.existsUserByEmail(user.getEmail())) throw new AppException(ErrorCode.EMAIL_EXIST);
        if(userRepo.existsUserByName(user.getName())) throw new AppException(ErrorCode.NAME_EXIST);
        if(!roleRepository.existsRoleByName("USER")) {
            Permission booking = Permission.builder()
                    .name("BOOKING_TICKET")
                    .description("Booking movie ticker by user")
                    .build();
            permissionRepository.save(booking);

            Set<Permission> permissionsUser = new HashSet<>();
            permissionsUser.add(booking);

            Role roleU = Role.builder()
                    .name("USER")
                    .description("User")
                    .permissions(permissionsUser)
                    .build();
            roleRepository.save(roleU);
        }
        Set<Role> roles = new HashSet<>();
        roles.add(roleRepository.findRoleByName("USER"));

        User user1 = User.builder()
                .email(user.getEmail())
                .name(user.getName())
                .status(true)
                .role(roles)
                .password(passwordEncoder.encode(user.getPassword()))
                .createAt(LocalDateTime.now())
                .build();
        userRepo.save(user1);

        return UserResponse.builder()
                .id(user1.getId())
                .email(user1.getEmail())
                .name(user1.getName())
                .role(buildRole(user1.getRole()))
                .build();
    }

    //build lại Token để gửi đi
    private String buildRole(Set<Role> roles){
        StringJoiner result = new StringJoiner(" ");
        if(!CollectionUtils.isEmpty(roles)) {
            for(Role r : roles){
                result.add("ROLE_" + r.getName());
                for (Permission p : r.getPermissions()){
                    result.add(p.getName());
                }
            }
        }
        return result.toString();
    }

    public UserResponse confirmLogin(String email, String password) {
        User user = userRepo.findUserByEmail(email);
        if(user == null){
            throw new AppException(ErrorCode.USER_NOT_EXIST);
        }else if(!user.isStatus()) {
            throw new AppException(ErrorCode.BLOCK_USER);
        }else {
            boolean checkPassword = passwordEncoder.matches(password, user.getPassword());
            if (!checkPassword) {
                throw new AppException(ErrorCode.PASSWORD_NOT_CORRECT);
            }
        }
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(buildRole(user.getRole()))
                .build();
    }
    public User findUserById(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }
    public List<UserResponse> findUserResponseById(List<Long> ids) {
        List<UserResponse> userResponses = new ArrayList<>();
        for (Long id : ids) {
            User u = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
            String roles = buildRole(u.getRole());
            UserResponse user = UserResponse.builder()
                    .id(u.getId())
                    .name(u.getName())
                    .email(u.getEmail())
                    .role(roles)
                    .build();
            userResponses.add(user);
        }
        return userResponses;
    }
    //Lấy ra ds user
    public List<User> userList() {
        return userRepo.findAll();
    }

    //BlockUser
    public boolean blockUser(Long id){
        if(!userRepo.existsUserById(id)) throw new AppException(ErrorCode.USER_NOT_EXIST);
        return userRepo.blockUser(id) > 0;
    }

    //Thêm role cho User
    @Transactional
    public UserResponse addRoleForUser(String roleName,long idUser){
        Role role = roleRepository.findRoleByName(roleName);
        if(role == null) throw new AppException(ErrorCode.ROLE_NOT_EXIST);
        User user = userRepo.findUserById(idUser);
        if(user == null) throw new AppException(ErrorCode.USER_NOT_EXIST);
        Set<Role> roles = user.getRole();
        if(roles.contains(role)) throw new AppException(ErrorCode.USER_CONTAINER_ROLE);
        roles.add(role);
        user.setRole(roles);
        userRepo.save(user);
        return UserResponse.builder()
                .email(user.getEmail())
                .name(user.getName())
                .role(buildRole(roles))
                .build();

    }



}
