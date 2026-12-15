<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion - SupportIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body class="auth auth-duo">
    <section class="auth-hero">
        <div class="marque">Support<span>IA</span></div>
        <p class="accroche">Une réponse immédiate, un conseiller quand il le faut.</p>
        <ul>
            <li>Réponses instantanées à partir de notre base d'aide</li>
            <li>Les articles sources sont toujours cités</li>
            <li>Transfert vers un conseiller humain en un clic</li>
        </ul>
    </section>

    <main class="auth-card">
        <h1>Connexion</h1>

        <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
        <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <label class="champ" for="email">Email</label>
            <input type="email" id="email" name="email" required autocomplete="username"
                   value="<c:out value='${email}'/>">

            <label class="champ" for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required autocomplete="current-password">

            <button type="submit">Se connecter</button>
        </form>

        <p class="lien">Pas encore de compte ? <a href="${pageContext.request.contextPath}/inscription">S'inscrire</a></p>
    </main>
</body>
</html>
