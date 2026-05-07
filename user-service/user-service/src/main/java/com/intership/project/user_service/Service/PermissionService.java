package com.intership.project.user_service.Service;

import com.intership.project.user_service.Error.AppException;
import com.intership.project.user_service.Error.ErrorCode;
import com.intership.project.user_service.Model.Permission;
import com.intership.project.user_service.Repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {
    @Autowired
    PermissionRepository permissionRepository;

    @Autowired
    RoleService roleService;

    //Tạo permission
    public Permission addPermission(Permission permission){
        if(permissionRepository.existsPermissionByName(permission.getName())) throw new AppException(ErrorCode.PERMISSION_EXIST);
        return permissionRepository.save(permission);
    }
    //xóa permission
    public void deletePermission(String permissionName){
        roleService.deletePermissionInRoles(permissionName);
        Permission permission = permissionRepository.findPermissionByName(permissionName);
        if(permission == null) throw new AppException(ErrorCode.PERMISSION_NOT_EXIST);
        try{
            permissionRepository.delete(permission);
        }catch (DataIntegrityViolationException e) {
           throw new RuntimeException("Cannot delete permission.Because permission is still used by role");
        } catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }
}
