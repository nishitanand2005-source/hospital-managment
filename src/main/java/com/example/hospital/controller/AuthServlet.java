package com.example.hospital.controller;

import com.example.hospital.model.User;
import com.example.hospital.service.AuthenticationService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class AuthServlet extends HttpServlet {
    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String body = req.getReader().lines().reduce("", (acc, line) -> acc + line);
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            String username = json.get("username").getAsString();
            String password = json.get("password").getAsString();

            User user = authService.login(username, password);

            if (user != null) {
                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.addProperty("userId", user.getUserId());
                response.addProperty("username", user.getUsername());
                response.addProperty("fullName", user.getFullName());
                response.addProperty("role", user.getRole().name());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(response.toString());
            } else {
                JsonObject response = new JsonObject();
                response.addProperty("success", false);
                response.addProperty("message", "Invalid credentials");
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.getWriter().write(response.toString());
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject error = new JsonObject();
            error.addProperty("success", false);
            error.addProperty("message", e.getMessage());
            resp.getWriter().write(error.toString());
        }
    }
}
