package com.boxtal.ticketing.model;

import java.util.List;

public record Agent(String id, List<Skill> skills, boolean available, int nbTickets, int nbTicketsMax) {}