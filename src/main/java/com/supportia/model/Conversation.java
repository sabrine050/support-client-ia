package com.supportia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversation")
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Utilisateur client;

    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Utilisateur agent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutConversation statut = StatutConversation.BOT;

    @Column(name = "echecs_consecutifs", nullable = false)
    private int echecsConsecutifs = 0;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut = LocalDateTime.now();

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Min(value = 1, message = "La note doit être comprise entre 1 et 5")
    @Max(value = 5, message = "La note doit être comprise entre 1 et 5")
    private Integer satisfaction;

    @Version
    private long version;

    public Conversation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }
    public Utilisateur getAgent() { return agent; }
    public void setAgent(Utilisateur agent) { this.agent = agent; }
    public StatutConversation getStatut() { return statut; }
    public void setStatut(StatutConversation statut) { this.statut = statut; }
    public int getEchecsConsecutifs() { return echecsConsecutifs; }
    public void setEchecsConsecutifs(int echecsConsecutifs) { this.echecsConsecutifs = echecsConsecutifs; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public Integer getSatisfaction() { return satisfaction; }
    public void setSatisfaction(Integer satisfaction) { this.satisfaction = satisfaction; }
    public long getVersion() { return version; }
}