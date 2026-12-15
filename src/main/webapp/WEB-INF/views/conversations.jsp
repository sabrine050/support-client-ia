<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes conversations</title>
      <meta name="viewport" content="width=device-width, initial-scale=1">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
    <nav>
    <a class="marque" href="${pageContext.request.contextPath}/client/conversations">Support<span>IA</span></a>
        <form method="post" action="${pageContext.request.contextPath}/deconnexion"
              style="display:inline; float:right;">
            <c:out value="${sessionScope.utilisateurNom}"/>
            <button type="submit">Déconnexion</button>
        </form>
    </nav>

    <h1>Mes conversations</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <form method="post" action="${pageContext.request.contextPath}/client/conversations">
        <button type="submit">Nouvelle conversation</button>
    </form>

    <table>
        <tr><th>N°</th><th>Début</th><th>Statut</th><th>Note</th><th></th></tr>
        <c:forEach var="c" items="${conversations}">
            <tr>
                <td><c:out value="${c.id}"/></td>
                <td><c:out value="${fn:replace(fn:substring(c.dateDebut, 0, 16), 'T', ' ')}"/></td>
                <td>
                    <span class="badge ${c.statut}">
                        <c:choose>
                            <c:when test="${c.statut == 'BOT'}">Avec l'assistant</c:when>
                            <c:when test="${c.statut == 'EN_ATTENTE'}">En attente d'un agent</c:when>
                            <c:when test="${c.statut == 'PRISE_EN_CHARGE'}">Avec un agent</c:when>
                            <c:otherwise>Terminée</c:otherwise>
                        </c:choose>
                    </span>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${not empty c.satisfaction}"><c:out value="${c.satisfaction}"/>/5</c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
                <td><a href="${pageContext.request.contextPath}/client/chat?id=${c.id}">Ouvrir</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty conversations}">
            <tr><td colspan="5">Aucune conversation. Cliquez sur « Nouvelle conversation ».</td></tr>
        </c:if>
    </table>
</body>
</html>