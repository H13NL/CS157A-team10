package edu.sjsu.team10.controller;

import java.io.IOException;

import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import edu.sjsu.team10.dao.PantryDAO;
import edu.sjsu.team10.dao.ConsumerRecipeDAO;
import edu.sjsu.team10.dao.UserDAO;
import edu.sjsu.team10.model.PantryItem;
import edu.sjsu.team10.model.Recipe;
import edu.sjsu.team10.model.User;
import edu.sjsu.team10.dao.OrderDAO;
import edu.sjsu.team10.model.OrderSummary;

@WebServlet("/consumer-dashboard")
public class ConsumerDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final PantryDAO pantryDAO = new PantryDAO();
    private final ConsumerRecipeDAO recipeDAO = new ConsumerRecipeDAO();
    private final UserDAO userDAO = new UserDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

    	// must be logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp" );
            return;
        }
        User user = (User) session.getAttribute("user");
        // must be a consumer
        if (!userDAO.isConsumer(user.getUserId())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only consumers can view this page.");
            return;
        }
        try {
        	// make a list for consumer's ingredient inventory
            List<PantryItem> pantryItems = pantryDAO.findByConsumer(user.getUserId());

            int lowCount = 0;
            
            //add item to low count if value < 2.0
            for (PantryItem item : pantryItems) {
                if (item.getQuantity() != null && item.getQuantity().doubleValue() <= 2.0) {
                    lowCount++;
                }
            }
            
            //placing retrieved data into re
            request.setAttribute("pantryItems", pantryItems);
            request.setAttribute("pantryCount", pantryItems.size());
            request.setAttribute("lowPantryCount", lowCount);
            List<OrderSummary> activeOrders = orderDAO.findActiveByConsumer(user.getUserId());
            request.setAttribute("activeOrders", activeOrders);
            request.setAttribute("activeOrderCount", activeOrders.size());
            List<Recipe> recipes = recipeDAO.findPublicRecipes(user.getUserId());
            request.setAttribute("recipes", recipes);
            
            int makeableCount = 0;

            for (Recipe recipe : recipes) {
                if (recipe.getMissingCount() == 0) {
                    makeableCount++;
                }
            }

            request.setAttribute("makeableCount", makeableCount);            
            request.getRequestDispatcher("/WEB-INF/views/consumer-dashboard.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Could not load consumer dashboard", e);
        }
    }
}
