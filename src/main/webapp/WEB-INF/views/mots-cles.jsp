<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mots-clés</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 700px; margin: 40px auto; }
        nav a { margin-right: 16px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        .ok { background: #e6f4ea; padding: 10px; margin: 10px 0; }
        .ko { background: #fdecea; padding: 10px; margin: 10px 0; }
        form.inline { display: inline; }
    </style>
</head>
<body>
       <nav>
           <a href="${pageContext.request.contextPath}/admin/articles">Articles</a>
           <a href="${pageContext.request.contextPath}/admin/mots-cles">Mots-clés</a>
           <form method="post" action="${pageContext.request.contextPath}/deconnexion"
                 style="display:inline; float:right;">
               <c:out value="${sessionScope.utilisateurNom}"/>
               <button type="submit">Déconnexion</button>
           </form>
       </nav>

    <h1>Gestion des mots-clés</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/mots-cles">
        <c:choose>
            <c:when test="${not empty motEdite}">
                <input type="hidden" name="action" value="modifier">
                <input type="hidden" name="id" value="${motEdite.id}">
                <input type="text" name="libelle" value="<c:out value='${motEdite.libelle}'/>" required maxlength="50">
                <button type="submit">Enregistrer</button>
                <a href="${pageContext.request.contextPath}/admin/mots-cles">Annuler</a>
            </c:when>
            <c:otherwise>
                <input type="hidden" name="action" value="creer">
                <input type="text" name="libelle" placeholder="Nouveau mot-clé" required maxlength="50">
                <button type="submit">Ajouter</button>
            </c:otherwise>
        </c:choose>
    </form>

    <table>
        <tr><th>ID</th><th>Libellé</th><th>Actions</th></tr>
        <c:forEach var="m" items="${motsCles}">
            <tr>
                <td>${m.id}</td>
                <td><c:out value="${m.libelle}"/></td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/mots-cles?edit=${m.id}">Modifier</a>
                    <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/mots-cles"
                          onsubmit="return confirm('Supprimer ce mot-clé ?');">
                        <input type="hidden" name="action" value="supprimer">
                        <input type="hidden" name="id" value="${m.id}">
                        <button type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
     <p><a href="${pageContext.request.contextPath}/admin/articles">Articles</a></p>
</body>
</html>