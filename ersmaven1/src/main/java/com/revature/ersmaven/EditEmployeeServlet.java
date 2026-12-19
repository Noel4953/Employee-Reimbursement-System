package com.revature.ersmaven;

import com.revature.models.User;
import com.revature.services.AuthService;
import com.revature.services.UserService;
import com.revature.util.ConnectionFactory;
import com.revature.util.Passwords;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/EditEmployeeServlet")
public class EditEmployeeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String username = session == null ? null : (String) session.getAttribute("username");
        if (username == null) {
            response.sendError(401);
            return;
        }
        String token = (String) session.getAttribute("profileToken");
        if (token == null || !token.equals(request.getParameter("profileToken"))) {
            response.sendError(403);
            return;
        }
        String newName = request.getParameter("username");
        String password = request.getParameter("password");
        boolean changing = password != null && !password.isEmpty();
        if (newName == null || newName.trim().isEmpty()
                || (changing && !Passwords.valid(password))) {
            response.sendError(400);
            return;
        }
        User user = new UserService().getByUsername(username).orElse(null);
        if (user == null || ((changing || !username.equals(newName))
                && new AuthService().login(username, request.getParameter("currentPassword")) == null)) {
            response.sendError(403);
            return;
        }
        String sql = "UPDATE user_table SET username=?, first_name=?, last_name=?, email=?, phone=?, address=?"
                + (changing ? ", password=?" : "") + " WHERE id=?";
        try (Connection conn = ConnectionFactory.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newName);
            stmt.setString(2, request.getParameter("fname"));
            stmt.setString(3, request.getParameter("lname"));
            stmt.setString(4, request.getParameter("email"));
            stmt.setLong(5, Long.parseLong(request.getParameter("phone")));
            stmt.setString(6, request.getParameter("address"));
            if (changing) stmt.setString(7, Passwords.hash(password));
            stmt.setInt(changing ? 8 : 7, user.getId());
            if (stmt.executeUpdate() != 1) {
                response.sendError(409);
                return;
            }
            session.removeAttribute("profileToken");
            session.setAttribute("username", newName);
            response.sendRedirect("HomeServlet");
        } catch (NumberFormatException e) {
            response.sendError(400);
        } catch (SQLException e) {
            response.sendError(409, "Profile update failed");
        }
    }
}
