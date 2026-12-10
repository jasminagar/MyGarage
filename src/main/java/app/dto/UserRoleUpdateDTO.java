package app.dto;

import lombok.Data;
import app.security.EnumRoles;
import java.util.Set;

@Data
public class UserRoleUpdateDTO {
    private Set<EnumRoles> roles;
}