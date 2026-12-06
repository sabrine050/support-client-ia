<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Conversation</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 760px; margin: 30px auto; }
        .ok { background: #e6f4ea; padding: 10px; margin: 10px 0; }
        .ko { background: #fdecea; padding: 10px; margin: 10px 0; }
        .statut { padding: 10px; border-radius: 6px; margin: 12px 0; }
        .statut.BOT { background: #e3f0fd; }
        .statut.EN_ATTENTE { background: #fff3cd; }
        .statut.PRISE_EN_CHARGE { background: #e6f4ea; }
        .statut.CLOSE { background: #eee; }
        #fil { margin: 16px 0; }
        .msg { padding: 10px 14px; border-radius: 10px; margin: 8px 0; max-width: 80%; white-space: pre-wrap; }
        .msg small { display: block; color: #666; margin-bottom: 4px; white-space: normal; }
        .msg.CLIENT { background: #d8e8ff; margin-left: auto; }
        .msg.BOT { background: #f0f0f0; }
        .msg.AGENT { background: #dff3e0; }
        .sources { margin-top: 8px; font-size: 13px; color: #444; white-space: normal; }
        textarea { width: 100%; box-sizing: border-box; padding: 8px; }
    </style>
</head>
<body>
    <p>
        <a href="${pageContext.request.contextPath}/client/conversations">&larr; Mes conversations</a>
        <form method="post" action="${pageContext.request.contextPath}/deconnexion"
              style="display:inline; float:right;">
            <c:out value="${sessionScope.utilisateurNom}"/>
            <button type="submit">Déconnexion</button>
        </form>
    </p>

    <h1>Conversation n° <c:out value="${conversation.id}"/></h1>

    <div class="statut ${conversation.statut}" id="bandeau-statut">
        <c:choose>
            <c:when test="${conversation.statut == 'BOT'}">Vous discutez avec l'assistant automatique.</c:when>
            <c:when test="${conversation.statut == 'EN_ATTENTE'}">Votre demande a été transmise : un agent va vous répondre dès que possible.</c:when>
            <c:when test="${conversation.statut == 'PRISE_EN_CHARGE'}">Un agent a pris votre conversation en charge.</c:when>
            <c:otherwise>Cette conversation est terminée.</c:otherwise>
        </c:choose>
    </div>
        <c:if test="${conversation.statut == 'CLOSE'}">
            <c:choose>
                <c:when test="${not empty conversation.satisfaction}">
                    <p>Votre note : <strong><c:out value="${conversation.satisfaction}"/>/5</strong>. Merci !</p>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${pageContext.request.contextPath}/client/notation">
                        <input type="hidden" name="id" value="${conversation.id}">
                        <p><strong>Comment s'est passée cette conversation ? (1 = mauvais, 5 = excellent)</strong></p>
                        <c:forEach var="n" begin="1" end="5">
                            <label style="margin-right:12px;">
                                <input type="radio" name="note" value="${n}" required> <c:out value="${n}"/>
                            </label>
                        </c:forEach>
                        <button type="submit">Envoyer ma note</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </c:if>

    <c:if test="${conversation.statut == 'BOT'}">
        <p>
            <button type="button" id="btn-agent">Parler à un agent</button>
        </p>
    </c:if>
    <div class="ko" id="erreur-js" style="display:none;"></div>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <div id="fil">
        <c:forEach var="m" items="${messages}">
            <div class="msg ${m.expediteur}">
                <small>
                    <c:choose>
                        <c:when test="${m.expediteur == 'CLIENT'}">Vous</c:when>
                        <c:when test="${m.expediteur == 'BOT'}">Assistant</c:when>
                        <c:otherwise>Agent</c:otherwise>
                    </c:choose>
                    - <c:out value="${fn:substring(m.dateEnvoi, 11, 16)}"/>
                </small>
                <c:out value="${m.contenu}"/>
                <c:if test="${not empty m.sources}">
                    <div class="sources">
                        Sources :
                        <c:forEach var="a" items="${m.sources}" varStatus="st">
                            <c:out value="${a.titre}"/><c:if test="${!st.last}">, </c:if>
                        </c:forEach>
                    </div>
                </c:if>
            </div>
        </c:forEach>
    </div>

    <c:if test="${conversation.statut != 'CLOSE'}">
        <form method="post" action="${pageContext.request.contextPath}/client/chat">
            <input type="hidden" name="id" value="${conversation.id}">
            <textarea name="texte" rows="3" maxlength="1000" required
                      placeholder="Écrivez votre message..."><c:out value="${texteSaisi}"/></textarea>
            <p><button type="submit">Envoyer</button></p>
        </form>
    </c:if>

    <script>
        window.scrollTo(0, document.body.scrollHeight);

        var boutonAgent = document.getElementById('btn-agent');
        if (boutonAgent) {
            boutonAgent.addEventListener('click', function () {
                boutonAgent.disabled = true;
                var zoneErreur = document.getElementById('erreur-js');
                zoneErreur.style.display = 'none';

                fetch('${pageContext.request.contextPath}/api/conversations/${conversation.id}/transfert', {
                    method: 'POST',
                    credentials: 'same-origin'
                })
                .then(function (reponse) {
                    return reponse.json().then(function (donnees) {
                        return { ok: reponse.ok, donnees: donnees };
                    });
                })
                .then(function (resultat) {
                    if (resultat.ok) {
                        window.location.reload();          // le nouveau statut s'affiche
                    } else {
                        zoneErreur.textContent = resultat.donnees.erreur || 'Transfert impossible.';
                        zoneErreur.style.display = 'block';
                        boutonAgent.disabled = false;
                    }
                })
                .catch(function () {
                    zoneErreur.textContent = 'Erreur réseau. Réessayez.';
                    zoneErreur.style.display = 'block';
                    boutonAgent.disabled = false;
                });
            });
        }
    </script>
</body>
</html>