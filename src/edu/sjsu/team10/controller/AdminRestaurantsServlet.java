package edu.sjsu.team10.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import edu.sjsu.team10.dao.RestaurantDAO;
import edu.sjsu.team10.model.User;
import edu.sjsu.team10.util.Forms;
import edu.sjsu.team10.util.RoleGuard;

// Only admins create restaurants. Each one gets a join code that chefs enter at sign-up.
@WebServlet("/admin/restaurants")
public class AdminRestaurantsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final RestaurantDAO restaurantDAO = new RestaurantDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User admin = RoleGuard.require(request, response, "admin");
        if (admin == null) {
            return;
        }

        try {
            request.setAttribute("restaurants", restaurantDAO.findAll());
        } catch (SQLException e) {
            throw new ServletException("Could not load restaurants", e);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin-restaurants.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User admin = RoleGuard.require(request, response, "admin");
        if (admin == null) {
            return;
        }

        String name = Forms.trim(request.getParameter("name"));
        String result;

        if (name.isEmpty() || name.length() > 150) {
            result = "invalid";
        } else {
            try {
                restaurantDAO.create(admin.getUserId(), name);
                result = "created";
            } catch (SQLIntegrityConstraintViolationException e) {
                result = "duplicate";
            } catch (SQLException e) {
                throw new ServletException("Could not create restaurant", e);
            }
        }

        // redirect after POST so a refresh doesn't create it twice
        response.sendRedirect(request.getContextPath() + "/admin/restaurants?msg=" + result);
    }
}
