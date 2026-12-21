package com.boxtal.ticketing.service;

import com.boxtal.ticketing.exception.NoAvailableAgentException;
import com.boxtal.ticketing.model.Agent;
import com.boxtal.ticketing.model.Customer;
import com.boxtal.ticketing.model.Ticket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static com.boxtal.ticketing.model.ClientType.STANDARD;
import static com.boxtal.ticketing.model.ClientType.VIP;
import static com.boxtal.ticketing.model.Skill.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class TicketingServiceTest {

    private final TicketingService ticketingService = new TicketingService();

    @Test
    void submitTicketMustThrowNoAvailableAgentException() {
        Customer customer = new Customer("1", STANDARD);
        Ticket ticket = new Ticket("ticket1", List.of(SKILL1, SKILL2), customer, null);
        assertThrows(NoAvailableAgentException.class, () -> ticketingService.selectAgent(ticket, List.of(), List.of()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTicketAndAgents")
    void submitTicketTest(
            String testName,
            Ticket ticket,
            List<Agent> affectedAgents,
            List<Agent> agents,
            Agent expectedAgent) throws NoAvailableAgentException {

        Agent selectedAgent = ticketingService.selectAgent(ticket, affectedAgents, agents);

        assertEquals(expectedAgent, selectedAgent);
    }

    private static Stream<Arguments> provideTicketAndAgents() {
        Customer standardCustomer = new Customer("1", STANDARD);
        Customer vipCustomer = new Customer("2", VIP);

        return Stream.of(
                Arguments.of(
                        "test client standard min ratio tickets/ticketsMax",
                        new Ticket("ticket1", List.of(SKILL1, SKILL2), standardCustomer, null),
                        List.of(
                                new Agent("1", List.of(SKILL1, SKILL2), true, 6, 10),
                                new Agent("2", List.of(SKILL1, SKILL2, SKILL3), true, 5, 10),
                                new Agent("3", List.of(SKILL1, SKILL2), true, 4, 10),
                                new Agent("4", List.of(SKILL1, SKILL2), true, 4, 9),
                                new Agent("5", List.of(SKILL4, SKILL5), true, 0, 9)
                        ),
                        List.of(),
                        new Agent("3", List.of(SKILL1, SKILL2), true, 4, 10)
                ),
                Arguments.of(
                        "test client standard min ratio tickets/ticketsMax et plus haut nbTicketsMax",
                        new Ticket("ticket1", List.of(SKILL1, SKILL2), standardCustomer, null),
                        null,
                        List.of(
                                new Agent("1", List.of(SKILL1, SKILL2), true, 6, 10),
                                new Agent("2", List.of(SKILL1, SKILL2, SKILL3), true, 5, 10),
                                new Agent("3", List.of(SKILL1, SKILL2), true, 4, 10),
                                new Agent("4", List.of(SKILL1, SKILL2), true, 8, 20),
                                new Agent("5", List.of(SKILL4, SKILL5), true, 0, 9)
                        ),
                        new Agent("4", List.of(SKILL1, SKILL2), true, 8, 20)
                ),
                Arguments.of(
                        "test client vip min nbTickets",
                        new Ticket("ticket1", List.of(SKILL1, SKILL2), vipCustomer, null),
                        List.of(
                                new Agent("1", List.of(SKILL1, SKILL2), true, 6, 10),
                                new Agent("2", List.of(SKILL1, SKILL2, SKILL3), true, 5, 10),
                                new Agent("3", List.of(SKILL1, SKILL2), true, 4, 10),
                                new Agent("4", List.of(SKILL1, SKILL2), true, 3, 5),
                                new Agent("5", List.of(SKILL4, SKILL5), true, 0, 9)
                        ),
                        null,
                        new Agent("4", List.of(SKILL1, SKILL2), true, 3, 5)
                ),
                Arguments.of(
                        "test client vip min nbTickets et nombre max de competences",
                        new Ticket("ticket1", List.of(SKILL1, SKILL2), vipCustomer, null),
                        List.of(
                                new Agent("1", List.of(SKILL1, SKILL2), true, 6, 10),
                                new Agent("2", List.of(SKILL1, SKILL2, SKILL3), true, 3, 10),
                                new Agent("3", List.of(SKILL1, SKILL2), true, 4, 10),
                                new Agent("4", List.of(SKILL1, SKILL2), true, 3, 15),
                                new Agent("5", List.of(SKILL4, SKILL5), true, 0, 9)
                        ),
                        List.of(),
                        new Agent("2", List.of(SKILL1, SKILL2, SKILL3), true, 3, 10)
                )
        );
    }
}
