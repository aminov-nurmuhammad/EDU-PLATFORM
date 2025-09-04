package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.enums.RoleType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SwitchRoleRequest {
    private RoleType role;
}