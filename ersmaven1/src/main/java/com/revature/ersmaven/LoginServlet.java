package com.revature.ersmaven;

import com.revature.models.User;
import com.revature.services.AuthService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = new AuthService().login(request.getParameter("username"), request.getParameter("password"));
        if (user == null) {
            response.sendError(401, "Invalid credentials");
            return;
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("username", user.getUsername());
        response.sendRedirect("HomeServlet");
    }
}
