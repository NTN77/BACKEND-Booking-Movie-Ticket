package com.intership.project.user_service.DTO.Reponse;

import com.intership.project.user_service.Model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UpdateRoleUserResponse {
    private String name;
    private String email;
    private Set<Role> role;
}

