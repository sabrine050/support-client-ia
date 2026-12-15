<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Conversation</title>
       <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/style.css">
</head>
<body>
    <nav>
    <a class="marque" href="${pageContext.request.contextPath}/client/conversations">Support<span>IA</span></a>
        <a href="${pageContext.request.contextPath}/client/conversations">&larr; Mes conversations</a>
        <form method="post" action="${pageContext.request.contextPath}/deconnexion"
              style="display:inline; float:right;">
            <c:out value="${sessionScope.utilisateurNom}"/>
            <button type="submit">Déconnexion</button>
        </form>
    </nav>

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
        <p><button type="button" id="btn-agent">Parler à un agent</button></p>
    </c:if>
    <div class="ko" id="erreur-js" style="display:none;"></div>

    <c:if test="${not empty message}"><div class="ok"><c:out value="${message}"/></div></c:if>
    <c:if test="${not empty erreur}"><div class="ko"><c:out value="${erreur}"/></div></c:if>

    <div id="fil">
        <c:forEach var="m" items="${messages}">
            <div class="msg ${m.expediteur}" data-id="${m.id}">
                <small>
                    <c:choose>
                        <c:when test="${m.expediteur == 'CLIENT'}">Vous</c:when>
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

        // ---------- Bouton "Parler à un agent" ----------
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
                        window.location.reload();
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

        // ---------- Temps réel : réception par WebSocket ----------
        <c:if test="${conversation.statut != 'CLOSE'}">
        (function () {
            var fil = document.getElementById('fil');
            var bandeau = document.getElementById('bandeau-statut');
            var libelles = { CLIENT: 'Vous', BOT: 'Assistant', AGENT: 'Agent' };
            var textesStatut = {
                BOT: "Vous discutez avec l'assistant automatique.",
                EN_ATTENTE: 'Votre demande a été transmise : un agent va vous répondre dès que possible.',
                PRISE_EN_CHARGE: 'Un agent a pris votre conversation en charge.',
                CLOSE: 'Cette conversation est terminée.'
            };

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
                    + '${pageContext.request.contextPath}/ws/conversations/${conversation.id}');

            ws.onmessage = function (evenement) {
                var d = JSON.parse(evenement.data);
                if (d.type === 'MESSAGE') {
                    ajouter(d);
                } else if (d.type === 'CHANGEMENT_STATUT') {
                    if (d.statut === 'CLOSE') {
                        window.location.reload();     // affiche le formulaire de notation
                        return;
                    }
                    bandeau.className = 'statut ' + d.statut;
                    bandeau.textContent = textesStatut[d.statut] || '';
                    var bouton = document.getElementById('btn-agent');
                    if (bouton && d.statut !== 'BOT') { bouton.style.display = 'none'; }
                }
            };
        })();
        </c:if>
    </script>
</body>
</html>