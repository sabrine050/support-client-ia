<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Utilisateurs</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/nav-admin.jspf" %>

    <h1>Utilisateurs</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <table>
        <tr><th>Nom</th><th>Email</th><th>Rôle</th><th>Compte</th><th>Actions</th></tr>
        <c:forEach var="u" items="${utilisateurs}">
            <tr>
                <td><c:out value="${u.nom}"/></td>
                <td><c:out value="${u.email}"/></td>
                <td><c:out value="${u.role}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${u.actif}"><span class="actif">Actif</span></c:when>
                        <c:otherwise><span class="inactif">Désactivé</span></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/utilisateurs?edit=${u.id}">Modifier</a>
                    <c:if test="${u.id != sessionScope.utilisateurId}">
                        <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/utilisateurs"
                              onsubmit="return confirm('Supprimer cet utilisateur ?');">
                            <input type="hidden" name="action" value="supprimer">
                            <input type="hidden" name="id" value="${u.id}">
                            <button type="submit">Supprimer</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </table>

    <h2>
        <c:choose>
            <c:when test="${not empty utilisateurEdite.id}">Modifier l'utilisateur</c:when>
            <c:otherwise>Nouvel utilisateur</c:otherwise>
        </c:choose>
    </h2>

    <form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs">
        <c:choose>
            <c:when test="${not empty utilisateurEdite.id}">
                <input type="hidden" name="action" value="modifier">
                <input type="hidden" name="id" value="${utilisateurEdite.id}">
            </c:when>
            <c:otherwise>
                <input type="hidden" name="action" value="creer">
            </c:otherwise>
        </c:choose>

        <label class="champ" for="nom">Nom</label>
        <input type="text" id="nom" name="nom" maxlength="100" required value="<c:out value='${utilisateurEdite.nom}'/>">

        <label class="champ" for="email">Email</label>
        <input type="email" id="email" name="email" required value="<c:out value='${utilisateurEdite.email}'/>">

        <label class="champ" for="role">Rôle</label>
        <select id="role" name="role" required>
            <option value="">-- Choisir --</option>
            <c:forEach var="r" items="${roles}">
                <option value="${r}" ${r == utilisateurEdite.role ? 'selected' : ''}><c:out value="${r}"/></option>
            </c:forEach>
        </select>

        <label class="champ" for="motDePasse">Mot de passe</label>
        <c:choose>
            <c:when test="${not empty utilisateurEdite.id}">
                <input type="password" id="motDePasse" name="motDePasse" autocomplete="new-password">
                <small>Laisser vide pour conserver le mot de passe actuel.</small>
            </c:when>
            <c:otherwise>
                <input type="password" id="motDePasse" name="motDePasse" required autocomplete="new-password">
                <small>8 caractères minimum, avec au moins une lettre et un chiffre.</small>
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty utilisateurEdite.id}">
            <label class="champ"><input type="checkbox" name="actif" ${utilisateurEdite.actif ? 'checked' : ''}> Compte actif (décocher pour interdire la connexion)</label>
        </c:if>

        <p>
            <button type="submit">Enregistrer</button>
            <c:if test="${not empty utilisateurEdite.id}"><a href="${pageContext.request.contextPath}/admin/utilisateurs">Annuler</a></c:if>
        </p>
    </form>
</body>
</html>