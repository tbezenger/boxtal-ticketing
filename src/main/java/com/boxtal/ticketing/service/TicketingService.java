package com.boxtal.ticketing.service;

import com.boxtal.ticketing.exception.NoAvailableAgentException;
import com.boxtal.ticketing.model.Agent;
import com.boxtal.ticketing.model.Ticket;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

public class TicketingService {

    private static Predicate<Agent> isEligibleForTicket(Ticket ticket) {
        return agent -> agent.available()
                && new HashSet<>(agent.skills()).containsAll(ticket.necessarySkills())
                && agent.nbTickets() < agent.nbTicketsMax();
    }

    public Agent selectAgent(Ticket ticket, List<Agent> affectedAgents, List<Agent> allAgents) throws NoAvailableAgentException {
        if (affectedAgents == null) affectedAgents = List.of();
        if (allAgents == null) allAgents = List.of();

        List<Agent> affectedAndEligibleAgents = affectedAgents.stream()
                .filter(isEligibleForTicket(ticket))
                .toList();

        List<Agent> eligibleAgent = affectedAndEligibleAgents.isEmpty() ?
                allAgents.stream()
                        .filter(isEligibleForTicket(ticket))
                        .toList()
                : affectedAndEligibleAgents;

        return selectAgent(ticket, eligibleAgent);
    }


    private Agent selectAgent(Ticket ticket, List<Agent> eligibleAgent) throws NoAvailableAgentException {
        Agent agent = switch (ticket.customer().type()) {
            case VIP -> selectAgentForVIPClient(eligibleAgent);
            case STANDARD -> selectAgentForStandardClient(eligibleAgent);
        };

        if (agent == null) {
            throw new NoAvailableAgentException("No agent is available for ticket :" + ticket);
        }
        return agent;
    }

    private Agent selectAgentForVIPClient(List<Agent> selectableAgents) {
        // celui qui a le moins de tickets puis le plus de compétences
        return selectableAgents.stream().min(
                Comparator.comparingInt(Agent::nbTickets)
                        .thenComparing(Comparator.comparing((Agent agent) -> agent.skills().size()).reversed())
        ).orElse(null);
    }

    private Agent selectAgentForStandardClient(List<Agent> selectableAgents) {
        // celui qui a le rapport nbTickets/nbTicketsMax le plus faible puis le nbTicketMax le plus élevé
        return selectableAgents.stream().min(
                Comparator.comparingDouble((Agent agent) -> (double) agent.nbTickets() / agent.nbTicketsMax())
                        .thenComparing(Comparator.comparingInt(Agent::nbTicketsMax).reversed())
        ).orElse(null);
    }
}
