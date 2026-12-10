package app.controllers;

import app.dao.UserDao;
import app.dto.UserDTO;
import app.entities.Car;
import app.entities.User;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.http.Context;
import app.security.EnumRoles;

import java.util.List;

import static io.javalin.apibuilder.ApiBuilder.*;

public class UserController {
    private final UserDao userDao;

    public UserController(UserDao userDao) {
        this.userDao = userDao;
    }

    public EndpointGroup getRoutes() {
        return () -> {
            get("/users/all", this::getAllUsers, EnumRoles.ADMIN );
            get("/users/get/{username}", this::getUserByUsername, EnumRoles.ADMIN);
            post("/users/delete", this::deleteUser, EnumRoles.ADMIN);
            post("/users/update/{id}", this::updateUser, EnumRoles.USER, EnumRoles.ADMIN);
            post("/users/{id}", this::getUserById, EnumRoles.ADMIN);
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

    public void updateUser(Context context) {
        Integer id = Integer.parseInt(context.pathParam("id"));

        User user = context.bodyAsClass(User.class);
        user.setId(id);

        User updatedUser = userDao.updateUser(user);

        context.json(updatedUser);
    }

    public void deleteUser(Context context) {
        Integer id = Integer.parseInt(context.pathParam("id"));

        User user = userDao.findUserById(id);

        if (user == null) {
            context.status(404);
            context.result("User not found");
            return;
        }

        userDao.deleteUser(user);

        context.status(204);
    }
}
