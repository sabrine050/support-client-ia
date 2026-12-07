package com.supportia.service;

import com.supportia.model.Expediteur;
import com.supportia.repository.StatsRepository;
import com.supportia.service.CalculStats.LigneMessage;
import com.supportia.service.StatsChatbot.VolumeCategorie;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Stateless
public class StatsChatbotService {

    static final int NB_QUESTIONS_AFFICHEES = 5;

    @EJB
    private StatsRepository statsRepository;

    public StatsChatbot calculer() {
        long total = statsRepository.compterConversations();
        long avecQuestion = statsRepository.compterConversationsAvecQuestion();
        long resolues = statsRepository.compterResoluesParBot();

        List<LigneMessage> lignes = new ArrayList<>();
        for (Object[] ligne : statsRepository.messagesChronologiques()) {
            lignes.add(new LigneMessage(((Number) ligne[0]).longValue(),
                    (Expediteur) ligne[1], (String) ligne[2]));
        }
        List<String> sansReponse = CalculStats.questionsSansReponse(lignes,
                Set.of(ChatbotService.MSG_REFORMULER, ChatbotService.MSG_ESCALADE));

        List<VolumeCategorie> volumes = new ArrayList<>();
        for (Object[] ligne : statsRepository.volumeParCategorie()) {
            volumes.add(new VolumeCategorie((String) ligne[0], ((Number) ligne[1]).longValue()));
        }

        return new StatsChatbot(total, avecQuestion, resolues,
                CalculStats.tauxPourcentage(resolues, avecQuestion),
                sansReponse.size(),
                CalculStats.regrouper(sansReponse, NB_QUESTIONS_AFFICHEES),
                volumes);
    }
}