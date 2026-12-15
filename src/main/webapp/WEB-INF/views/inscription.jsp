<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Inscription - SupportIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body class="auth auth-duo">
    <section class="auth-hero">
        <div class="marque">Support<span>IA</span></div>
        <p class="accroche">Créez votre compte et obtenez de l'aide en quelques secondes.</p>
        <ul>
            <li>Un assistant disponible à tout moment</li>
            <li>L'historique de vos conversations conservé</li>
            <li>Un conseiller humain si l'assistant ne suffit pas</li>
        </ul>
    </section>

    <main class="auth-card">
        <h1>Créer un compte</h1>

        <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

        <form method="post" action="${pageContext.request.contextPath}/inscription">
            <label class="champ" for="nom">Nom</label>
            <input type="text" id="nom" name="nom" maxlength="100" required autocomplete="name"
                   value="<c:out value='${nom}'/>">

            <label class="champ" for="email">Email</label>
            <input type="email" id="email" name="email" required autocomplete="email"
                   value="<c:out value='${email}'/>">

            <label class="champ" for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required autocomplete="new-password">
            <small>8 caractères minimum, avec au moins une lettre et un chiffre.</small>

            <label class="champ" for="confirmation">Confirmation</label>
            <input type="password" id="confirmation" name="confirmation" required autocomplete="new-password">

            <button type="submit">S'inscrire</button>
        </form>

        <p class="lien">Déjà inscrit ? <a href="${pageContext.request.contextPath}/login">Se connecter</a></p>
    </main>
</body>
</html>
