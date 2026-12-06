<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes conversations</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 900px; margin: 40px auto; }
        table { width: 100%; border-collapse: collapse; margin: 16px 0 30px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        .ok { background: #e6f4ea; padding: 10px; margin: 10px 0; }
        .ko { background: #fdecea; padding: 10px; margin: 10px 0; }
        .badge { padding: 2px 8px; border-radius: 6px; }
        .BOT { background: #e3f0fd; }
        .EN_ATTENTE { background: #fff3cd; }
        .PRISE_EN_CHARGE { background: #e6f4ea; }
        .CLOSE { background: #eee; }
    </style>
</head>
<body>
    <nav>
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