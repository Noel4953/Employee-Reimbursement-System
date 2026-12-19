package com.revature.ersmaven;

import com.revature.models.Role;
import com.revature.models.User;
import com.revature.services.UserService;
import com.revature.util.Passwords;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || username.trim().isEmpty()
                || !Passwords.valid(password)
                || !password.equals(request.getParameter("repeatPassword"))) {
            response.sendError(400);
            return;
        }
        User input = new User();
        input.setUsername(username);
        input.setPassword(password);
        input.setRole(Role.EMPLOYEE);
        if (new UserService().create(input) == null) {
            response.sendError(400, "Registration failed");
            return;
        }
        response.sendRedirect("login.html");
    }
}
