package edu.sjsu.team10.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import edu.sjsu.team10.dao.UserDAO;
import edu.sjsu.team10.util.Forms;

// Self sign-up for consumers, restockers, and chefs.
//   consumer:  active right away
//   restocker: must wait for an admin to approve them before logging in
//   chef:      joins an existing restaurant with its join code (only admins create restaurants)
@WebServlet("/signup")
public class SignupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/signup.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        String role = request.getParameter("role");
        if (!"restocker".equals(role) && !"chef".equals(role)) {
            role = "consumer";
        }
        String name = Forms.trim(request.getParameter("name"));
        String email = Forms.trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String companyName = Forms.trim(request.getParameter("companyName"));
        // codes are stored upper case; accept them typed in any case
        String joinCode = Forms.trim(request.getParameter("joinCode")).toUpperCase();

        // keep what they typed (never the password) so an error doesn't wipe the form
        request.setAttribute("role", role);
        request.setAttribute("name", name);
        request.setAttribute("email", email);
        request.setAttribute("companyName", companyName);
        request.setAttribute("joinCode", joinCode);

        if (name.isEmpty() || email.isEmpty() || password == null || password.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()
                || ("restocker".equals(role) && companyName.isEmpty())
                || ("chef".equals(role) && joinCode.isEmpty())) {
            showError(request, response, "missing");
            return;
        }
        if (name.length() > 100 || email.length() > 255 || companyName.length() > 150) {
            showError(request, response, "toolong");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showError(request, response, "mismatch");
            return;
        }

        String next;
        try {
            if ("restocker".equals(role)) {
                userDAO.createRestocker(name, email, password, companyName);
                next = "pending";
            } else if ("chef".equals(role)) {
                if (!userDAO.createChef(name, email, password, joinCode)) {
                    showError(request, response, "badcode");
                    return;
                }
                next = "success";
            } else {
                userDAO.createConsumer(name, email, password);
                next = "success";
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            showError(request, response, "duplicate");
            return;
        } catch (SQLException e) {
            throw new ServletException("Could not create account", e);
        }

        response.sendRedirect(request.getContextPath() + "/login.jsp?signup=" + next);
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, String error)
            throws ServletException, IOException {
        request.setAttribute("error", error);
        request.getRequestDispatcher("/signup.jsp").forward(request, response);
    }
}
