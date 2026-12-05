<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Inscription</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 380px; margin: 60px auto; }
        label { display: block; margin: 12px 0 4px; font-weight: bold; }
        input { width: 100%; padding: 8px; box-sizing: border-box; }
        button { margin-top: 16px; padding: 8px 16px; }
        .ko { background: #fdecea; padding: 10px; margin: 10px 0; }
        small { color: #666; }
    </style>
</head>
<body>
    <h1>Créer un compte</h1>

    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <form method="post" action="${pageContext.request.contextPath}/inscription">
        <label for="nom">Nom</label>
        <input type="text" id="nom" name="nom" maxlength="100" required value="<c:out value='${nom}'/>">

        <label for="email">Email</label>
        <input type="email" id="email" name="email" required value="<c:out value='${email}'/>">

        <label for="motDePasse">Mot de passe</label>
        <input type="password" id="motDePasse" name="motDePasse" required>
        <small>8 caractères minimum, avec au moins une lettre et un chiffre.</small>

        <label for="confirmation">Confirmation</label>
        <input type="password" id="confirmation" name="confirmation" required>

        <button type="submit">S'inscrire</button>
    </form>

    <p>Déjà inscrit ? <a href="${pageContext.request.contextPath}/login">Se connecter</a></p>
</body>
</html>