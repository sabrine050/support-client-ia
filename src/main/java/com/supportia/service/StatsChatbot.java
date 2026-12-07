package com.supportia.service;

import java.util.List;

/** Résultat des statistiques du chatbot (classe à getters pour être lue par les JSP). */
public class StatsChatbot {

    public static class QuestionFrequente {
        private final String question;
        private final long occurrences;

        public QuestionFrequente(String question, long occurrences) {
            this.question = question;
            this.occurrences = occurrences;
        }
        public String getQuestion() { return question; }
        public long getOccurrences() { return occurrences; }
    }

    public static class VolumeCategorie {
        private final String categorie;
        private final long nombre;

        public VolumeCategorie(String categorie, long nombre) {
            this.categorie = categorie;
            this.nombre = nombre;
        }
        public String getCategorie() { return categorie; }
        public long getNombre() { return nombre; }
    }

    private final long totalConversations;
    private final long conversationsAvecQuestion;
    private final long resoluesParBot;
    private final double tauxResolution;
    private final long questionsSansReponse;
    private final List<QuestionFrequente> questionsFrequentes;
    private final List<VolumeCategorie> volumeParCategorie;

    public StatsChatbot(long totalConversations, long conversationsAvecQuestion, long resoluesParBot,
                        double tauxResolution, long questionsSansReponse,
                        List<QuestionFrequente> questionsFrequentes,
                        List<VolumeCategorie> volumeParCategorie) {
        this.totalConversations = totalConversations;
        this.conversationsAvecQuestion = conversationsAvecQuestion;
        this.resoluesParBot = resoluesParBot;
        this.tauxResolution = tauxResolution;
        this.questionsSansReponse = questionsSansReponse;
        this.questionsFrequentes = questionsFrequentes;
        this.volumeParCategorie = volumeParCategorie;
    }

    public long getTotalConversations() { return totalConversations; }
    public long getConversationsAvecQuestion() { return conversationsAvecQuestion; }
    public long getResoluesParBot() { return resoluesParBot; }
    public long getNonResolues() { return conversationsAvecQuestion - resoluesParBot; }
    public double getTauxResolution() { return tauxResolution; }
    public long getQuestionsSansReponse() { return questionsSansReponse; }
    public List<QuestionFrequente> getQuestionsFrequentes() { return questionsFrequentes; }
    public List<VolumeCategorie> getVolumeParCategorie() { return volumeParCategorie; }

    /** Plus grand volume : sert à dessiner les barres proportionnelles. */
    public long getVolumeMax() {
        long max = 0;
        for (VolumeCategorie v : volumeParCategorie) {
            max = Math.max(max, v.getNombre());
        }
        return max;
    }
}