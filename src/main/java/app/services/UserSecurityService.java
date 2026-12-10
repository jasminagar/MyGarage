package app.services;

import app.dao.RoleDao;
import app.dao.UserDao;
import app.dto.UserUpdateDTO;
import app.entities.Role;
import app.entities.User;
import app.security.EnumRoles;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class UserSecurityService {
    private final UserDao userdao;
    private final RoleDao roleDao;

    public UserSecurityService(UserDao userdao, RoleDao roleDao) {
        this.userdao = userdao;
        this.roleDao = roleDao;
    }

    public User updateUser(String username, String currentUsername, UserUpdateDTO updateDTO) {
        User existingUser = userdao.findUserByUsername(username);

        if (existingUser == null) {
            return null;
        }

        User currentUser = userdao.findUserByUsername(currentUsername);

        if (currentUser == null) {
            throw new SecurityException("Brugeren blev ikke fundet");
        }

        boolean isAdmin = currentUser.getRolesAsStrings()
                .contains(EnumRoles.ADMIN);

        if (!isAdmin && !currentUser.getUsername().equals(existingUser.getUsername())) {
            throw new SecurityException(
                    "Du har ikke adgang til at opdatere denne bruger"
            );
        }

        existingUser.setUsername(updateDTO.getUsername());
        if (updateDTO.getPassword() != null &&
                !updateDTO.getPassword().isBlank()) {
            existingUser.updatePassword(updateDTO.getPassword());
        }

        return userdao.updateUser(existingUser);
    }

    public User updateUserRoles(
            String username,
            String currentUsername,
            Set<EnumRoles> roles
    ) {
        User currentUser = userdao.findUserByUsername(currentUsername);

        if (currentUser == null ||
                !currentUser.getRolesAsStrings().contains(EnumRoles.ADMIN)) {
            throw new SecurityException(
                    "Kun administratorer må ændre brugerroller"
            );
        }

        User existingUser = userdao.findUserByUsername(username);

        if (existingUser == null) {
            return null;
        }

        Set<Role> newRoles = roles.stream()
                .map(roleDao::findRoleByName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (newRoles.size() != roles.size()) {
            throw new IllegalArgumentException("En eller flere roller findes ikke");
        }

        existingUser.setRoles(newRoles);

        return userdao.updateUser(existingUser);
    }
}
