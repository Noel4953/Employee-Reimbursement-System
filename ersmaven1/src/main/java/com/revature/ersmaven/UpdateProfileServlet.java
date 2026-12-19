package com.revature.ersmaven;

import com.revature.models.User;
import com.revature.services.UserService;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/UpdateProfileServlet")
public class UpdateProfileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session == null ? null : (String) session.getAttribute("username");
        if (username == null) {
            response.sendError(401);
            return;
        }
        User user = new UserService().getByUsername(username).orElse(null);
        if (user == null) {
            response.sendError(403);
            return;
        }
        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        PrintWriter out = response.getWriter();
        String token = UUID.randomUUID().toString();
        session.setAttribute("profileToken", token);
        out.println("<title>Edit profile</title><form method='post' action='EditEmployeeServlet'>");
        out.println("<input type='hidden' name='profileToken' value='" + token + "'>");
        field(out, "Username", "username", username);
        field(out, "First name", "fname", user.getFirstName());
        field(out, "Last name", "lname", user.getLastName());
        field(out, "Email", "email", user.getEmail());
        field(out, "Phone", "phone", Long.toString(user.getPhone()));
        field(out, "Address", "address", user.getAddress());
        out.println("<label>Current password (required to change username or password) "
                + "<input type='password' name='currentPassword' autocomplete='current-password'></label><br>");
        out.println("<label>New password (leave blank to keep current password) "
                + "<input type='password' name='password' autocomplete='new-password'></label><br>");
        out.println("<button>Update profile</button></form>");
    }

    private void field(PrintWriter out, String label, String name, String value) {
        String safe = value == null ? "" : value.replace("&", "&amp;").replace("'", "&#39;")
                .replace("<", "&lt;").replace(">", "&gt;");
        out.println("<label>" + label + " <input name='" + name + "' value='" + safe + "'></label><br>");
    }
}
