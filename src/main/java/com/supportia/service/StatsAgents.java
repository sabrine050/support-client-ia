package com.supportia.service;

import java.util.List;

/** Résultat des statistiques des agents (lu par la JSP via des getters). */
public class StatsAgents {

    public static class LigneAgent {
        private final String nom;
        private final long prisesEnCharge;
        private final long cloturees;
        private final Double noteMoyenne;   // null tant qu'aucune conversation n'est notée

        public LigneAgent(String nom, long prisesEnCharge, long cloturees, Double noteMoyenne) {
            this.nom = nom;
            this.prisesEnCharge = prisesEnCharge;
            this.cloturees = cloturees;
            this.noteMoyenne = noteMoyenne;
        }
        public String getNom() { return nom; }
        public long getPrisesEnCharge() { return prisesEnCharge; }
        public long getCloturees() { return cloturees; }
        public Double getNoteMoyenne() { return noteMoyenne; }
    }

    private final long enAttente;
    private final long enCours;
    private final long cloturees;
    private final List<LigneAgent> agents;

    public StatsAgents(long enAttente, long enCours, long cloturees, List<LigneAgent> agents) {
        this.enAttente = enAttente;
        this.enCours = enCours;
        this.cloturees = cloturees;
        this.agents = agents;
    }

    public long getEnAttente() { return enAttente; }
    public long getEnCours() { return enCours; }
    public long getCloturees() { return cloturees; }
    public List<LigneAgent> getAgents() { return agents; }
}