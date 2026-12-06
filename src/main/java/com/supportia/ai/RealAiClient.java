package com.supportia.ai;

import com.supportia.model.Article;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/** Appel réel à l'API de messages d'Anthropic avec java.net.http. */
public class RealAiClient implements AiClient {

    private static final URI URL = URI.create("https://api.anthropic.com/v1/messages");

    // Un seul HttpClient pour toute l'application (il gère un pool de connexions)
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final String cleApi;
    private final String modele;
    private final Duration delai;

    public RealAiClient(String cleApi, String modele, Duration delai) {
        this.cleApi = cleApi;
        this.modele = modele;
        this.delai = delai;
    }

    @Override
    public String repondre(String question, List<Article> extraits, List<AiMessage> historique)
            throws AiException {

        JsonArrayBuilder messages = Json.createArrayBuilder();
        for (AiMessage m : PromptIa.historiqueValide(historique)) {
            messages.add(Json.createObjectBuilder()
                    .add("role", m.role())
                    .add("content", m.contenu()));
        }
        messages.add(Json.createObjectBuilder()
                .add("role", "user")
                .add("content", question));

        String corps = Json.createObjectBuilder()
                .add("model", modele)
                .add("max_tokens", 500)
                .add("system", PromptIa.systeme(extraits))
                .add("messages", messages)
                .build()
                .toString();

        HttpRequest requete = HttpRequest.newBuilder(URL)
                .timeout(delai)
                .header("content-type", "application/json")
                .header("x-api-key", cleApi)
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(corps, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> reponse;
        try {
            reponse = HTTP.send(requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new AiException("Délai dépassé lors de l'appel à l'IA.", e);
        } catch (IOException e) {
            throw new AiException("Impossible de joindre l'IA : " + e.getClass().getSimpleName(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiException("Appel à l'IA interrompu.", e);
        }

        int code = reponse.statusCode();
        if (code == 401 || code == 403) {
            throw new AiException("Clé d'API refusée (HTTP " + code + ").");
        }
        if (code == 429) {
            throw new AiException("Quota ou débit dépassé (HTTP 429).");
        }
        if (code >= 500) {
            throw new AiException("Service IA indisponible (HTTP " + code + ").");
        }
        if (code != 200) {
            throw new AiException("Erreur de l'API IA (HTTP " + code + ").");
        }

        String texte = extraireTexte(reponse.body());
        if (texte.isEmpty()) {
            throw new AiException("Réponse de l'IA vide.");
        }
        if (PromptIa.aucuneReponse(texte)) {
            throw new AiException("L'IA ne trouve pas la réponse dans les articles.");
        }
        return texte;
    }

    /** Extrait le premier bloc de texte de la réponse JSON. */
    private static String extraireTexte(String json) throws AiException {
        try (JsonReader lecteur = Json.createReader(new StringReader(json))) {
            JsonObject racine = lecteur.readObject();
            JsonArray contenu = racine.getJsonArray("content");
            if (contenu != null) {
                for (int i = 0; i < contenu.size(); i++) {
                    JsonObject bloc = contenu.getJsonObject(i);
                    if ("text".equals(bloc.getString("type", ""))) {
                        return bloc.getString("text", "").trim();
                    }
                }
            }
        } catch (JsonException | ClassCastException e) {
            throw new AiException("Réponse de l'IA illisible.", e);
        }
        throw new AiException("Réponse de l'IA vide.");
    }
}