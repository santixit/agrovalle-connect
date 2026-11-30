package co.edu.uniajc.agrovalle.api.dto;

/** Token de acceso, esquema de autorización y vigencia en segundos. */
public record TokenResponse(String accessToken, String tokenType, long expiresIn) { }
