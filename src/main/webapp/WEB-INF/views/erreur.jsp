<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 600px; margin: 100px auto; text-align: center; }
        h1 { font-size: 64px; margin: 0; color: #999; }
    </style>
</head>
<body>
    <c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
    <h1><c:out value="${empty code ? 500 : code}"/></h1>
    <c:choose>
        <c:when test="${code == 403}"><p>Accès refusé : vous n'avez pas les droits pour cette page.</p></c:when>
        <c:when test="${code == 404}"><p>Page introuvable.</p></c:when>
        <c:otherwise><p>Une erreur est survenue. Réessayez, ou contactez l'administrateur.</p></c:otherwise>
    </c:choose>
    <p><a href="${pageContext.request.contextPath}/">Retour à l'accueil</a></p>
</body>
</html>