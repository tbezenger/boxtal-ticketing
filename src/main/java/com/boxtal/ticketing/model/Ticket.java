package com.boxtal.ticketing.model;


import java.util.List;

public record Ticket(String id, List<Skill> necessarySkills, Customer customer, Agent agent) {}
