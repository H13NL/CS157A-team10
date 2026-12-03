<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="edu.sjsu.team10.util.Html" %>
<%
    // SignupServlet forwards back here on an error, with what the user typed (never the password)
    String error = (String) request.getAttribute("error");
    String role = (String) request.getAttribute("role");
    if (role == null) {
        role = request.getParameter("role");
    }
    if (!"restocker".equals(role) && !"chef".equals(role)) {
        role = "consumer";
    }
    Object name = request.getAttribute("name");
    Object email = request.getAttribute("email");
    Object companyName = request.getAttribute("companyName");
    Object joinCode = request.getAttribute("joinCode");

    String errorText = null;
    if ("missing".equals(error)) { errorText = "Please complete every field."; }
    else if ("toolong".equals(error)) { errorText = "One of the fields is too long."; }
    else if ("mismatch".equals(error)) { errorText = "Passwords do not match."; }
    else if ("duplicate".equals(error)) { errorText = "An account with that email already exists."; }
    else if ("badcode".equals(error)) { errorText = "No restaurant has that join code. Ask a chef at your restaurant, or an administrator, for the code."; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign Up | WhatsOnTheMenu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/app.css">
</head>
<body class="auth-page">

<header class="topbar auth-topbar">
    <a class="brand" href="<%= request.getContextPath() %>/index.jsp">
        <span class="brand-mark">W</span>
        <span>WhatsOnTheMenu</span>
    </a>
    <a class="back-link" href="<%= request.getContextPath() %>/login.jsp">Already have an account? Log in</a>
</header>

<main class="auth-layout">
    <section class="auth-intro">
        <p class="eyebrow">JOIN WHATSONTHEMENU</p>
        <h1>One place for pantries, kitchens, and suppliers.</h1>
        <p>Home cooks track their pantry and plan meals, chefs manage their restaurant's
           inventory, and restockers supply ingredients to kitchens.</p>
    </section>

    <section class="auth-card">
        <h2>Create your account</h2>
        <p class="form-help">Choose the kind of account you need.</p>

        <% if (errorText != null) { %>
        <p class="flash flash-error"><%= errorText %></p>
        <% } %>

        <form action="<%= request.getContextPath() %>/signup" method="post">
            <fieldset class="role-options">
                <legend>I am a…</legend>
                <label class="role-choice">
                    <input type="radio" name="role" value="consumer" <%= "consumer".equals(role) ? "checked" : "" %>>
                    <span><strong>Home cook</strong><small>Track your pantry</small></span>
                </label>
                <label class="role-choice">
                    <input type="radio" name="role" value="chef" <%= "chef".equals(role) ? "checked" : "" %>>
                    <span><strong>Chef</strong><small>Join a restaurant</small></span>
                </label>
                <label class="role-choice">
                    <input type="radio" name="role" value="restocker" <%= "restocker".equals(role) ? "checked" : "" %>>
                    <span><strong>Restocker</strong><small>Supply kitchens</small></span>
                </label>
            </fieldset>

            <label for="name">Full name</label>
            <input id="name" name="name" type="text" maxlength="100" placeholder="Your name"
                   value="<%= Html.escape(name) %>" required>

            <label for="email">Email address</label>
            <input id="email" name="email" type="email" maxlength="255" placeholder="you@example.com"
                   value="<%= Html.escape(email) %>" required>

            <div class="role-field" data-role="chef">
                <label for="joinCode">Restaurant join code</label>
                <input id="joinCode" name="joinCode" type="text" maxlength="6" placeholder="e.g. TEAM10"
                       value="<%= Html.escape(joinCode) %>" autocomplete="off">
                <small class="field-hint">Get this code from a chef at your restaurant or from an administrator.</small>
            </div>

            <div class="role-field" data-role="restocker">
                <label for="companyName">Company name</label>
                <input id="companyName" name="companyName" type="text" maxlength="150" placeholder="Your supply company"
                       value="<%= Html.escape(companyName) %>">
                <small class="field-hint">An administrator must approve restocker accounts before you can log in.</small>
            </div>

            <label for="password">Password</label>
            <input id="password" name="password" type="password" placeholder="Create a password" required>

            <label for="confirmPassword">Confirm password</label>
            <input id="confirmPassword" name="confirmPassword" type="password" placeholder="Re-enter your password" required>

            <button class="button primary full-width" type="submit">Create account <span>→</span></button>
        </form>
    </section>
</main>

<script>
// show only the extra field for the chosen account type, and require it
(function () {
    const radios = document.querySelectorAll('input[name="role"]');
    const fields = document.querySelectorAll('.role-field');
    function sync() {
        const role = document.querySelector('input[name="role"]:checked').value;
        fields.forEach(function (field) {
            const on = field.dataset.role === role;
            field.hidden = !on;
            field.querySelector('input').required = on;
        });
    }
    radios.forEach(function (r) { r.addEventListener('change', sync); });
    sync();
})();
</script>
</body>
</html>
