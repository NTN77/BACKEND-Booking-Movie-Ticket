package com.intership.project.user_service.Repository;

import com.intership.project.user_service.Model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRepository extends JpaRepository<Role,String> {
    boolean existsRoleByName(String name);
    Role findRoleByName(String name);
    @Query("SELECT r FROM Role r JOIN r.permissions p WHERE p.name =:permissionName")
    public List<Role> findRolesByPermissionsName(@Param("permissionName") String permissionName);
}
