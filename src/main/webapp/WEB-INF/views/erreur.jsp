<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Erreur - SupportIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body class="auth">
    <main class="auth-card" style="text-align:center;">
        <c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
        <div class="code-erreur"><c:out value="${empty code ? 500 : code}"/></div>
        <c:choose>
            <c:when test="${code == 403}"><p>Accès refusé : vous n'avez pas les droits pour cette page.</p></c:when>
            <c:when test="${code == 404}"><p>Page introuvable.</p></c:when>
            <c:otherwise><p>Une erreur est survenue. Réessayez, ou contactez l'administrateur.</p></c:otherwise>
        </c:choose>
        <p><a href="${pageContext.request.contextPath}/">Retour à l'accueil</a></p>
    </main>
</body>
</html>
