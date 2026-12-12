<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Tableau de bord</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 900px; margin: 40px auto; }
        nav a { margin-right: 16px; }
        .cartes { display: flex; gap: 14px; flex-wrap: wrap; margin: 16px 0; }
        .carte { flex: 1; min-width: 170px; border: 1px solid #ccc; border-radius: 8px; padding: 14px; }
        .carte .valeur { font-size: 28px; font-weight: bold; }
        .carte .legende { color: #555; font-size: 13px; }
        table { width: 100%; border-collapse: collapse; margin: 12px 0 30px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        .barre { background: #cfe3ff; height: 16px; border-radius: 4px; }
        h2 { margin-top: 36px; border-bottom: 2px solid #ddd; padding-bottom: 6px; }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/views/nav-admin.jspf" %>

    <h1>Tableau de bord</h1>

    <%-- ===== SECTION 1 : ASSISTANT (chatbot) ===== --%>
    <h2>1. Assistant automatique</h2>

    <div class="cartes">
        <div class="carte">
            <div class="valeur"><c:out value="${statsChatbot.tauxResolution}"/> %</div>
            <div class="legende">Taux de résolution par le bot</div>
        </div>
        <div class="carte">
            <div class="valeur"><c:out value="${statsChatbot.conversationsAvecQuestion}"/></div>
            <div class="legende">Conversations avec question (sur <c:out value="${statsChatbot.totalConversations}"/>)</div>
        </div>
        <div class="carte">
            <div class="valeur"><c:out value="${statsChatbot.resoluesParBot}"/></div>
            <div class="legende">Résolues par le bot</div>
        </div>
        <div class="carte">
            <div class="valeur"><c:out value="${statsChatbot.nonResolues}"/></div>
            <div class="legende">Non résolues (agent ou échec)</div>
        </div>
        <div class="carte">
            <div class="valeur"><c:out value="${statsChatbot.questionsSansReponse}"/></div>
            <div class="legende">Questions sans réponse du bot</div>
        </div>
    </div>

    <h3>Questions sans réponse les plus fréquentes</h3>
    <table>
        <tr><th>Question</th><th style="width:120px;">Occurrences</th></tr>
        <c:forEach var="q" items="${statsChatbot.questionsFrequentes}">
            <tr>
                <td><c:out value="${q.question}"/></td>
                <td><c:out value="${q.occurrences}"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty statsChatbot.questionsFrequentes}">
            <tr><td colspan="2">Aucune question sans réponse.</td></tr>
        </c:if>
    </table>

    <h3>Volume par catégorie (réponses du bot)</h3>
    <table>
        <tr><th style="width:200px;">Catégorie</th><th style="width:90px;">Réponses</th><th></th></tr>
        <c:forEach var="v" items="${statsChatbot.volumeParCategorie}">
            <tr>
                <td><c:out value="${v.categorie}"/></td>
                <td><c:out value="${v.nombre}"/></td>
                <td><div class="barre" style="width: ${v.nombre * 100 / statsChatbot.volumeMax}%;"></div></td>
            </tr>
        </c:forEach>
        <c:if test="${empty statsChatbot.volumeParCategorie}">
            <tr><td colspan="3">Aucune réponse du bot pour le moment.</td></tr>
        </c:if>
    </table>

    <%-- ===== SECTION 2 : AGENTS (Étudiant 2) ===== --%>
        <h2>2. Agents</h2>

        <div class="cartes">
            <div class="carte">
                <div class="valeur"><c:out value="${statsAgents.enAttente}"/></div>
                <div class="legende">Conversations en attente</div>
            </div>
            <div class="carte">
                <div class="valeur"><c:out value="${statsAgents.enCours}"/></div>
                <div class="legende">Prises en charge (en cours)</div>
            </div>
            <div class="carte">
                <div class="valeur"><c:out value="${statsAgents.cloturees}"/></div>
                <div class="legende">Clôturées</div>
            </div>
        </div>

        <h3>Activité par agent</h3>
        <table>
            <tr><th>Agent</th><th>Conversations prises</th><th>Clôturées</th><th>Note moyenne</th></tr>
            <c:forEach var="a" items="${statsAgents.agents}">
                <tr>
                    <td><c:out value="${a.nom}"/></td>
                    <td><c:out value="${a.prisesEnCharge}"/></td>
                    <td><c:out value="${a.cloturees}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${empty a.noteMoyenne}">-</c:when>
                            <c:otherwise><c:out value="${a.noteMoyenne}"/> / 5</c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty statsAgents.agents}">
                <tr><td colspan="4">Aucun agent.</td></tr>
            </c:if>
        </table>
    </body>
</html>