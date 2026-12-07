<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Articles d'aide</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 900px; margin: 40px auto; }
        nav a { margin-right: 16px; }
        table { width: 100%; border-collapse: collapse; margin: 16px 0 30px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; vertical-align: top; }
        .ok { background: #e6f4ea; padding: 10px; margin: 10px 0; }
        .ko { background: #fdecea; padding: 10px; margin: 10px 0; }
        .publie { background: #e6f4ea; padding: 2px 8px; border-radius: 6px; }
        .brouillon { background: #eee; padding: 2px 8px; border-radius: 6px; }
        form.inline { display: inline; }
        label.champ { display: block; margin: 12px 0 4px; font-weight: bold; }
        input[type=text], textarea, select { width: 100%; padding: 6px; box-sizing: border-box; }
        .mots label { display: inline-block; margin: 4px 12px 4px 0; }
    </style>
</head>
<body>
    <nav>
        <a href="${pageContext.request.contextPath}/admin/articles">Articles</a>
        <a href="${pageContext.request.contextPath}/admin/mots-cles">Mots-clés</a>
        <a href="${pageContext.request.contextPath}/admin/tableau-de-bord">Tableau de bord</a>
        <form method="post" action="${pageContext.request.contextPath}/deconnexion"
              style="display:inline; float:right;">
            <c:out value="${sessionScope.utilisateurNom}"/>
            <button type="submit">Déconnexion</button>
        </form>
    </nav>

    <h1>Articles d'aide</h1>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <form method="get" action="${pageContext.request.contextPath}/admin/articles">
        <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher un article" style="width:300px;">
        <button type="submit">Rechercher</button>
        <c:if test="${not empty q}"><a href="${pageContext.request.contextPath}/admin/articles">Effacer</a></c:if>
    </form>

    <table>
        <tr><th>Titre</th><th>Catégorie</th><th>Mots-clés</th><th>Statut</th><th>Actions</th></tr>
        <c:forEach var="a" items="${articles}">
            <tr>
                <td><c:out value="${a.titre}"/></td>
                <td><c:out value="${a.categorie.nom}"/></td>
                <td>
                    <c:forEach var="m" items="${a.motsCles}" varStatus="st">
                        <c:out value="${m.libelle}"/><c:if test="${!st.last}">, </c:if>
                    </c:forEach>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${a.publie}"><span class="publie">Publié</span></c:when>
                        <c:otherwise><span class="brouillon">Brouillon</span></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/articles?edit=${a.id}">Modifier</a>
                    <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/articles"
                          onsubmit="return confirm('Supprimer cet article ?');">
                        <input type="hidden" name="action" value="supprimer">
                        <input type="hidden" name="id" value="${a.id}">
                        <button type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty articles}">
            <tr><td colspan="5">Aucun article.</td></tr>
        </c:if>
    </table>

    <h2>
        <c:choose>
            <c:when test="${not empty articleEdite.id}">Modifier l'article</c:when>
            <c:otherwise>Nouvel article</c:otherwise>
        </c:choose>
    </h2>

    <form method="post" action="${pageContext.request.contextPath}/admin/articles">
        <c:choose>
            <c:when test="${not empty articleEdite.id}">
                <input type="hidden" name="action" value="modifier">
                <input type="hidden" name="id" value="${articleEdite.id}">
            </c:when>
            <c:otherwise>
                <input type="hidden" name="action" value="creer">
            </c:otherwise>
        </c:choose>

        <label class="champ" for="titre">Titre</label>
        <input type="text" id="titre" name="titre" maxlength="200" required value="<c:out value='${articleEdite.titre}'/>">

        <label class="champ" for="categorieId">Catégorie</label>
        <select id="categorieId" name="categorieId" required>
            <option value="">-- Choisir --</option>
            <c:forEach var="c" items="${categories}">
                <option value="${c.id}" ${c.id == categorieChoisie ? 'selected' : ''}><c:out value="${c.nom}"/></option>
            </c:forEach>
        </select>

        <label class="champ">Mots-clés</label>
        <div class="mots">
            <c:forEach var="m" items="${motsCles}">
                <label><input type="checkbox" name="motCleIds" value="${m.id}" ${selection.contains(m.id) ? 'checked' : ''}> <c:out value="${m.libelle}"/></label>
            </c:forEach>
            <c:if test="${empty motsCles}">
                Aucun mot-clé : <a href="${pageContext.request.contextPath}/admin/mots-cles">créez-en un d'abord</a>.
            </c:if>
        </div>

        <label class="champ" for="contenu">Contenu</label>
        <textarea id="contenu" name="contenu" rows="6" required><c:out value="${articleEdite.contenu}"/></textarea>

        <label class="champ"><input type="checkbox" name="publie" ${articleEdite.publie ? 'checked' : ''}> Publier l'article (le chatbot ne lit que les articles publiés)</label>

        <p>
            <button type="submit">Enregistrer</button>
            <c:if test="${not empty articleEdite.id}"><a href="${pageContext.request.contextPath}/admin/articles">Annuler</a></c:if>
        </p>
    </form>
</body>
</html>