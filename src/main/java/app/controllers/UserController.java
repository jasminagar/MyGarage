package app.controllers;

import app.dao.UserDao;
import app.dto.UserDTO;
import app.dto.UserResponseDTO;
import app.dto.UserRoleUpdateDTO;
import app.dto.UserUpdateDTO;
import app.entities.Car;
import app.entities.User;
import app.services.UserSecurityService;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.http.Context;
import app.security.EnumRoles;

import java.util.List;

import static io.javalin.apibuilder.ApiBuilder.*;

public class UserController {
    private final UserDao userDao;
    private final UserSecurityService securityService;

    public UserController(UserDao userDao, UserSecurityService securityService) {
        this.userDao = userDao;
        this.securityService = securityService;
    }

    public EndpointGroup getRoutes() {
        return () -> {
            get("/users/all", this::getAllUsers, EnumRoles.ADMIN);
            get("/users/get/{username}", this::getUserByUsername, EnumRoles.ADMIN);

            delete("/users/delete/{username}", this::deleteUser, EnumRoles.ADMIN);

            post("/users/update/{username}", this::updateUser,
                    EnumRoles.USER, EnumRoles.ADMIN);

            post("/users/update-roles/{username}", this::updateUserRoles,
                    EnumRoles.ADMIN);

            get("/users/{id}", this::getUserById, EnumRoles.ADMIN);
        };
    }

    private void getAllUsers(Context ctx) {
        try {
            List<User> allUsers = userDao.findAllUsers();
            ctx.status(200);
            ctx.json(allUsers);
        } catch (Exception e) {
            ctx.status(500);
            ctx.json("Could not retrieve cars");
        }
    }

    public void getUserByUsername(Context context) {
        String username = context.pathParam("username");

        User user = userDao.findUserByUsername(username);

        if (user == null) {
            context.status(404);
            context.result("User not found");
            return;
        }

        context.json(user);
    }

    public void getUserById(Context context) {
        Integer id = Integer.parseInt(context.pathParam("id"));

        User user = userDao.findUserById(id);

        if (user == null) {
            context.status(404);
            context.result("User not found");
            return;
        }

        context.json(user);
    }

    public void updateUserRoles(Context context) {
        try {
            String username = context.pathParam("username");

            UserDTO tokenUser = context.attribute("user");

            if (tokenUser == null) {
                context.status(401).result("Not authenticated");
                return;
            }

            UserRoleUpdateDTO roleDTO =
                    context.bodyAsClass(UserRoleUpdateDTO.class);

            User updatedUser = securityService.updateUserRoles(
                    username,
                    tokenUser.getUsername(),
                    roleDTO.getRoles()
            );

            if (updatedUser == null) {
                context.status(404).result("User not found");
                return;
            }

            context.json(new UserResponseDTO(
                    updatedUser.getUsername(),
                    updatedUser.getRolesAsStrings()
            ));

        } catch (SecurityException e) {
            context.status(403).result(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            context.status(500).result("Could not update user roles");
        }
    }

    public void updateUser(Context context) {
        try {
            String username = context.pathParam("username");

            UserDTO tokenUser = context.attribute("user");

            if (tokenUser == null) {
                context.status(401).result("Not authenticated");
                return;
            }

            UserUpdateDTO updateDTO =
                    context.bodyAsClass(UserUpdateDTO.class);

            User updatedUser = securityService.updateUser(
                    username,
                    tokenUser.getUsername(),
                    updateDTO
            );

            if (updatedUser == null) {
                context.status(404).result("User not found");
                return;
            }

            context.json(new UserResponseDTO(
                    updatedUser.getUsername(),
                    updatedUser.getRolesAsStrings()
            ));

        } catch (SecurityException e) {
            context.status(403).result(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            context.status(500).result("Could not update user");
        }
    }

    public void deleteUser(Context context) {
        String username = context.pathParam("username");

        User user = userDao.findUserByUsername(username);

        if (user == null) {
            context.status(404).result("User not found");
            return;
        }

        userDao.deleteUser(user);

        context.status(204);
    }
}
