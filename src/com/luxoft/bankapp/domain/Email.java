package com.luxoft.bankapp.domain;

public record Email(Client client, String from, String to, String subject, String body) {
}