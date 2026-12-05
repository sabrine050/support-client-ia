<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Connexion</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 380px; margin: 80px auto; }
        label { display: block; margin: 12px 0 4px; font-weight: bold; }
        input { width: 100%; padding: 8px; box-sizing: border-box; }
        button { margin-top: 16px; padding: 8px 16px; }
        .ok { background: #e6f4ea; padding: 10px; margin: 10px 0; }
        .ko { background: #fdecea; padding: 10px; margin: 10px 0; }
    </style>
</head>
<body>
    <h1>Connexion</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" required value="<c:out value='${email}'/>">

        <label for="motDePasse">Mot de passe</label>
        <input type="password" id="motDePasse" name="motDePasse" required>

        <button type="submit">Se connecter</button>
    </form>

    <p>Pas encore de compte ? <a href="${pageContext.request.contextPath}/inscription">S'inscrire</a></p>
</body>
</html>