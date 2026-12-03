package edu.sjsu.team10.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import edu.sjsu.team10.dao.RecipeDAO;
import edu.sjsu.team10.model.User;
import edu.sjsu.team10.util.Forms;
import edu.sjsu.team10.util.RoleGuard;

@WebServlet("/consumer-recipe-copy")
public class ConsumerRecipeCopyServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final RecipeDAO recipeDAO = new RecipeDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

    	//mus	t be consumer and logged in
        User consumer = RoleGuard.require(request, response, "consumer");

        if (consumer == null) {
            return;
        }

        Integer recipeId =
            Forms.parseId(request.getParameter("recipeId"));

        if (recipeId == null) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid recipe ID."
            );
            return;
        }

        try {
            int copiedRecipeId =
                recipeDAO.copyPrivate(
                    recipeId,
                    consumer.getUserId()
                );

            response.sendRedirect(
                request.getContextPath()
                + "/consumer-recipes?id="
                + copiedRecipeId
                + "&msg=copied"
            );

        } catch (SQLException e) {
            throw new ServletException(
                "Could not copy public recipe",
                e
            );
        }
    }
}