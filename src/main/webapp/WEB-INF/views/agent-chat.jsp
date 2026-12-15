<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Conversation (agent)</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
    <nav>
        <a class="marque" href="${pageContext.request.contextPath}/agent/conversations">Support<span>IA</span></a>
        <a href="${pageContext.request.contextPath}/agent/conversations">&larr; Espace agent</a>
        <form method="post" action="${pageContext.request.contextPath}/deconnexion"
              style="display:inline; float:right;">
            <c:out value="${sessionScope.utilisateurNom}"/>
            <button type="submit">Déconnexion</button>
        </form>
    </nav>

    <h1>Conversation n° <c:out value="${conversation.id}"/> - <c:out value="${conversation.client.nom}"/></h1>

    <c:set var="estMienne" value="${conversation.agent.id == sessionScope.utilisateurId}"/>

    <div class="statut ${conversation.statut}">
        <c:choose>
            <c:when test="${conversation.statut == 'EN_ATTENTE'}">En attente : personne ne l'a encore prise en charge.</c:when>
            <c:when test="${conversation.statut == 'PRISE_EN_CHARGE'}">Prise en charge par vous.</c:when>
            <c:when test="${conversation.statut == 'CLOSE'}">Conversation terminée
                <c:if test="${not empty conversation.satisfaction}"> - note du client : <c:out value="${conversation.satisfaction}"/>/5</c:if>.
            </c:when>
            <c:otherwise>Avec l'assistant automatique.</c:otherwise>
        </c:choose>
    </div>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>
    <div class="ko" id="erreur-js" style="display:none;"></div>
    <small id="etat-temps-reel"></small>

    <c:if test="${conversation.statut == 'EN_ATTENTE'}">
        <form method="post" action="${pageContext.request.contextPath}/agent/conversations">
            <input type="hidden" name="action" value="prendre">
            <input type="hidden" name="id" value="${conversation.id}">
            <button type="submit">Prendre en charge cette conversation</button>
        </form>
    </c:if>

    <div id="fil">
        <c:forEach var="m" items="${messages}">
            <div class="msg ${m.expediteur}" data-id="${m.id}">
                <small>
                    <c:choose>
                        <c:when test="${m.expediteur == 'CLIENT'}">Client</c:when>
                        <c:when test="${m.expediteur == 'BOT'}">Assistant</c:when>
                        <c:otherwise>Agent</c:otherwise>
                    </c:choose>
                    - <c:out value="${fn:substring(m.dateEnvoi, 11, 16)}"/>
                </small>
                <span class="texte"><c:out value="${m.contenu}"/></span>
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

    <c:if test="${conversation.statut == 'PRISE_EN_CHARGE' && estMienne}">
        <form method="post" action="${pageContext.request.contextPath}/agent/chat" id="form-reponse">
            <input type="hidden" name="action" value="repondre">
            <input type="hidden" name="id" value="${conversation.id}">
            <textarea id="texte" name="texte" rows="3" maxlength="1000" required
                      placeholder="Votre réponse..."><c:out value="${texteSaisi}"/></textarea>
            <p><button type="submit">Envoyer</button></p>
        </form>
        <form method="post" action="${pageContext.request.contextPath}/agent/chat"
              onsubmit="return confirm('Clôturer cette conversation ?');">
            <input type="hidden" name="action" value="cloturer">
            <input type="hidden" name="id" value="${conversation.id}">
            <button type="submit">Clôturer la conversation</button>
        </form>
    </c:if>

    <c:if test="${conversation.statut != 'CLOSE'}">
    <script>
        (function () {
            var conversationId = ${conversation.id};
            var fil = document.getElementById('fil');
            var etat = document.getElementById('etat-temps-reel');
            var zoneErreur = document.getElementById('erreur-js');
            var formulaire = document.getElementById('form-reponse');
            var champ = document.getElementById('texte');
            var libelles = { CLIENT: 'Client', BOT: 'Assistant', AGENT: 'Agent' };

            window.scrollTo(0, document.body.scrollHeight);

            function ajouter(d) {
                if (fil.querySelector('[data-id="' + d.id + '"]')) { return; }   // déjà affiché
                var div = document.createElement('div');
                div.className = 'msg ' + d.expediteur;
                div.setAttribute('data-id', d.id);
                var petit = document.createElement('small');
                petit.textContent = (libelles[d.expediteur] || d.expediteur) + ' - ' + d.date.substring(11, 16);
                div.appendChild(petit);
                var texte = document.createElement('span');
                texte.className = 'texte';
                texte.textContent = d.contenu;          // texte brut : pas de XSS
                div.appendChild(texte);   // texte brut : pas de XSS
                fil.appendChild(div);
                window.scrollTo(0, document.body.scrollHeight);
            }

            var protocole = location.protocol === 'https:' ? 'wss://' : 'ws://';
            var ws = new WebSocket(protocole + location.host
                    + '${pageContext.request.contextPath}/ws/conversations/' + conversationId);

            ws.onopen = function () { etat.textContent = 'Temps réel : connecté.'; };
            ws.onclose = function () { etat.textContent = 'Temps réel : déconnecté (rechargez la page).'; };

            ws.onmessage = function (evenement) {
                var d = JSON.parse(evenement.data);
                if (d.type === 'MESSAGE') {
                    ajouter(d);
                } else if (d.type === 'CHANGEMENT_STATUT') {
                    window.location.reload();
                } else if (d.type === 'ERREUR') {
                    zoneErreur.textContent = d.contenu;
                    zoneErreur.style.display = 'block';
                }
            };

            if (formulaire) {
                formulaire.addEventListener('submit', function (e) {
                    if (ws.readyState === WebSocket.OPEN) {        // envoi par WebSocket
                        e.preventDefault();
                        var texte = champ.value.trim();
                        if (!texte) { return; }
                        zoneErreur.style.display = 'none';
                        ws.send(JSON.stringify({ type: 'MESSAGE', conversationId: conversationId, contenu: texte }));
                        champ.value = '';
                    }
                    // sinon : le formulaire part normalement en POST (repli)
                });
            }
        })();
    </script>
    </c:if>
</body>
</html>