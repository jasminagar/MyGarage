package app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import app.security.EnumRoles;

import java.util.Set;

@Data
@AllArgsConstructor
public class UserResponseDTO {
    private String username;
    private Set<EnumRoles> roles;
}