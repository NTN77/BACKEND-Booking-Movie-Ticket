package com.intership.project.user_service.Repository;

import com.intership.project.user_service.Model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionRepository extends JpaRepository<Permission,String> {
    boolean existsPermissionByName(String name);
    Permission findPermissionByName(String name);
}
