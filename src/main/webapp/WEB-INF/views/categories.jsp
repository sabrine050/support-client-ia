<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Catégories</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/nav-admin.jspf" %>

    <h1>Catégories</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <table>
        <tr><th>Nom</th><th>Description</th><th>Actions</th></tr>
        <c:forEach var="c" items="${categories}">
            <tr>
                <td><c:out value="${c.nom}"/></td>
                <td><c:out value="${c.description}"/></td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/categories?edit=${c.id}">Modifier</a>
                    <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/categories"
                          onsubmit="return confirm('Supprimer cette catégorie ?');">
                        <input type="hidden" name="action" value="supprimer">
                        <input type="hidden" name="id" value="${c.id}">
                        <button type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty categories}">
            <tr><td colspan="3">Aucune catégorie.</td></tr>
        </c:if>
    </table>

    <h2>
        <c:choose>
            <c:when test="${not empty categorieEditee.id}">Modifier la catégorie</c:when>
            <c:otherwise>Nouvelle catégorie</c:otherwise>
        </c:choose>
    </h2>

    <form method="post" action="${pageContext.request.contextPath}/admin/categories">
        <c:choose>
            <c:when test="${not empty categorieEditee.id}">
                <input type="hidden" name="action" value="modifier">
                <input type="hidden" name="id" value="${categorieEditee.id}">
            </c:when>
            <c:otherwise>
                <input type="hidden" name="action" value="creer">
            </c:otherwise>
        </c:choose>

        <label class="champ" for="nom">Nom</label>
        <input type="text" id="nom" name="nom" maxlength="100" required value="<c:out value='${categorieEditee.nom}'/>">

        <label class="champ" for="description">Description</label>
        <textarea id="description" name="description" rows="3" maxlength="255"><c:out value="${categorieEditee.description}"/></textarea>

        <p>
            <button type="submit">Enregistrer</button>
            <c:if test="${not empty categorieEditee.id}"><a href="${pageContext.request.contextPath}/admin/categories">Annuler</a></c:if>
        </p>
    </form>
</body>
</html>