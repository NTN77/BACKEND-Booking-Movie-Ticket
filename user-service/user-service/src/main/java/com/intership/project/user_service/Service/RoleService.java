package com.intership.project.user_service.Service;

import com.intership.project.user_service.DTO.Resquest.RoleRequest;
import com.intership.project.user_service.Error.AppException;
import com.intership.project.user_service.Error.ErrorCode;
import com.intership.project.user_service.Model.Permission;
import com.intership.project.user_service.Model.Role;
import com.intership.project.user_service.Repository.PermissionRepository;
import com.intership.project.user_service.Repository.RoleRepository;
import com.intership.project.user_service.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RoleService {
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    PermissionRepository permissionRepository;
    @Autowired
    UserRepo userRepo;
    //tạo role
    public Role addRole(RoleRequest role){
        if(roleRepository.existsRoleByName(role.getName())) throw new AppException(ErrorCode.ROLE_EXIST);
        Role role1 = new Role();
        role1.setName(role.getName());
        role1.setDescription(role.getDescription());
        Set<Permission> permissions = new HashSet<>();
        for (String p : role.getPermissions()){
            Permission per = permissionRepository.findPermissionByName(p);
            if(per == null) throw new AppException(ErrorCode.PERMISSION_NOT_EXIST);
            permissions.add(per);
        }
        role1.setPermissions(permissions);
        return roleRepository.save(role1);
    }

    //add Permission
    public Role addPermission(String nameRole,String PermissionName){
        if(!roleRepository.existsRoleByName(nameRole)) throw new AppException(ErrorCode.ROLE_NOT_EXIST);
        if(!permissionRepository.existsPermissionByName(PermissionName)) throw new AppException(ErrorCode.PERMISSION_NOT_EXIST);

        Role role = roleRepository.findRoleByName(nameRole);
        Set<Permission> permissions = role.getPermissions();
        permissions.add(permissionRepository.findPermissionByName(PermissionName));
        role.setPermissions(permissions);
        roleRepository.save(role);
        return role;
    }

    //delete Permission
    public Role deletePermission(String nameRole,String permissionName) {
        if(!roleRepository.existsRoleByName(nameRole)) throw new AppException(ErrorCode.ROLE_NOT_EXIST);
        if(!permissionRepository.existsPermissionByName(permissionName)) throw new AppException(ErrorCode.PERMISSION_NOT_EXIST);

        Role role = roleRepository.findRoleByName(nameRole);
        Set<Permission> permissions = role.getPermissions();
        permissions.remove(permissionRepository.findPermissionByName(permissionName));
        role.setPermissions(permissions);
        roleRepository.save(role);
        return role;
    }
    //Tìm xóa permission trong các role
    public void deletePermissionInRoles(String permissionName){
        List<Role> roleList = roleRepository.findRolesByPermissionsName(permissionName);
        for(Role r : roleList){
            deletePermission(r.getName(),permissionName);
        }
    }
    public List<Role> getRoleList(){
        return roleRepository.findAll();
    }
}
