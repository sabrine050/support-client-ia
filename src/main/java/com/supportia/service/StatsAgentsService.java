package com.supportia.service;

import com.supportia.model.StatutConversation;
import com.supportia.repository.StatsRepository;
import com.supportia.service.StatsAgents.LigneAgent;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class StatsAgentsService {

    @EJB
    private StatsRepository statsRepository;

    public StatsAgents calculer() {
        List<LigneAgent> lignes = new ArrayList<>();
        for (Object[] ligne : statsRepository.statsParAgent()) {
            long prises = ((Number) ligne[2]).longValue();
            long cloturees = ligne[3] == null ? 0 : ((Number) ligne[3]).longValue();
            Double moyenne = ligne[4] == null
                    ? null : Math.round(((Number) ligne[4]).doubleValue() * 10) / 10.0;
            lignes.add(new LigneAgent((String) ligne[1], prises, cloturees, moyenne));
        }
        return new StatsAgents(
                statsRepository.compterParStatut(StatutConversation.EN_ATTENTE),
                statsRepository.compterParStatut(StatutConversation.PRISE_EN_CHARGE),
                statsRepository.compterParStatut(StatutConversation.CLOSE),
                lignes);
    }
}