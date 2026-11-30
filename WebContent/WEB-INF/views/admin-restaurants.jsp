<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="edu.sjsu.team10.model.Restaurant" %>
<%@ page import="edu.sjsu.team10.util.Html" %>
<%@ page import="java.util.List" %>
<%
    String adminNav = "restaurants";
    List<Restaurant> restaurants = (List<Restaurant>) request.getAttribute("restaurants");

    // result of the last action (set by AdminRestaurantsServlet's redirect)
    String msg = request.getParameter("msg");
    String flashText = null;
    boolean flashError = false;
    if ("created".equals(msg)) { flashText = "Restaurant created. Share its join code with the chefs who work there."; }
    else if ("duplicate".equals(msg)) { flashText = "A restaurant with that name already exists."; flashError = true; }
    else if ("invalid".equals(msg)) { flashText = "Enter a restaurant name of up to 150 characters."; flashError = true; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Restaurants | WhatsOnTheMenu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/app.css">
</head>
<body class="dashboard-page">
<%@ include file="admin-header.jspf" %>

<main class="dashboard-main">
    <section class="dashboard-heading">
        <div>
            <p class="eyebrow">ADMINISTRATOR</p>
            <h1>Restaurants</h1>
            <p>Only administrators can add restaurants. Chefs join one at sign-up by entering its join code.</p>
        </div>
    </section>

    <% if (flashText != null) { %>
    <p class="flash <%= flashError ? "flash-error" : "flash-success" %>"><%= flashText %></p>
    <% } %>

    <section class="panel inventory-add">
        <form class="add-form" action="<%= ctx %>/admin/restaurants" method="post">
            <label>
                <span>New restaurant name</span>
                <input type="text" name="name" maxlength="150" required placeholder="e.g. Downtown Diner">
            </label>
            <button class="button primary" type="submit">Create restaurant</button>
        </form>
    </section>

    <section class="panel">
        <div class="panel-header"><div><p class="eyebrow">RESTAURANTS</p><h2><%= restaurants.size() %> restaurant<%= restaurants.size() == 1 ? "" : "s" %></h2></div></div>

        <% if (restaurants.isEmpty()) { %>
        <p class="form-help">No restaurants yet. Create one above.</p>
        <% } %>

        <% for (Restaurant r : restaurants) { %>
        <div class="admin-row">
            <span class="food-icon green"><%= Html.escape(r.getRestaurantName().substring(0, 1).toUpperCase()) %></span>
            <div class="admin-row-name">
                <strong><%= Html.escape(r.getRestaurantName()) %></strong>
                <small><%= r.getChefCount() %> chef<%= r.getChefCount() == 1 ? "" : "s" %></small>
            </div>
            <span class="role-pill">Join code: <strong><%= Html.escape(r.getJoinCode()) %></strong></span>
        </div>
        <% } %>
    </section>
</main>
<footer class="app-footer"><span>© 2026 Team 10 · WhatsOnTheMenu</span><span>Admin workspace</span></footer>
</body>
</html>
