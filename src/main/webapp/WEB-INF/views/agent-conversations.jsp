<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Espace agent</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
    <nav>
        <a href="${pageContext.request.contextPath}/agent/conversations">Espace agent</a>
        <form method="post" action="${pageContext.request.contextPath}/deconnexion"
              style="display:inline; float:right;">
            <c:out value="${sessionScope.utilisateurNom}"/>
            <button type="submit">Déconnexion</button>
        </form>
    </nav>

    <h1>Espace agent</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <h2>File d'attente (<c:out value="${fileAttente.size()}"/>)</h2>
    <table>
        <tr><th>N°</th><th>Client</th><th>Depuis</th><th>Actions</th></tr>
        <c:forEach var="c" items="${fileAttente}">
            <tr>
                <td><c:out value="${c.id}"/></td>
                <td><c:out value="${c.client.nom}"/></td>
                <td><c:out value="${fn:replace(fn:substring(c.dateDebut, 0, 16), 'T', ' ')}"/></td>
                <td>
                    <a href="${pageContext.request.contextPath}/agent/chat?id=${c.id}">Voir</a>
                    <form class="inline" method="post" action="${pageContext.request.contextPath}/agent/conversations">
                        <input type="hidden" name="action" value="prendre">
                        <input type="hidden" name="id" value="${c.id}">
                        <button type="submit">Prendre en charge</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty fileAttente}"><tr><td colspan="4">Aucune conversation en attente.</td></tr></c:if>
    </table>

    <h2>Mes conversations en cours</h2>
    <table>
        <tr><th>N°</th><th>Client</th><th>Depuis</th><th></th></tr>
        <c:forEach var="c" items="${enCours}">
            <tr>
                <td><c:out value="${c.id}"/></td>
                <td><c:out value="${c.client.nom}"/></td>
                <td><c:out value="${fn:replace(fn:substring(c.dateDebut, 0, 16), 'T', ' ')}"/></td>
                <td><a href="${pageContext.request.contextPath}/agent/chat?id=${c.id}">Ouvrir</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty enCours}"><tr><td colspan="4">Aucune conversation en cours.</td></tr></c:if>
    </table>

    <h2>Mes conversations terminées</h2>
    <table>
        <tr><th>N°</th><th>Client</th><th>Note du client</th><th></th></tr>
        <c:forEach var="c" items="${terminees}">
            <tr>
                <td><c:out value="${c.id}"/></td>
                <td><c:out value="${c.client.nom}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${not empty c.satisfaction}"><c:out value="${c.satisfaction}"/>/5</c:when>
                        <c:otherwise>Pas encore notée</c:otherwise>
                    </c:choose>
                </td>
                <td><a href="${pageContext.request.contextPath}/agent/chat?id=${c.id}">Relire</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty terminees}"><tr><td colspan="4">Aucune conversation terminée.</td></tr></c:if>
    </table>
</body>
</html>