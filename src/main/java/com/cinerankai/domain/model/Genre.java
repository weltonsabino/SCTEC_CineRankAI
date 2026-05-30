package com.cinerankai.domain.model;

/**
 * Enum representando os gêneros cinematográficos válidos no sistema.
 * Lista fixa e padronizada — qualquer valor fora deste enum é rejeitado.
 */
public enum Genre {

    ACTION("Ação"),
    ANIME("Anime"),
    ANIMATION("Animação"),
    ADVENTURE("Aventura"),
    CLASSICS("Clássicos"),
    COMEDY("Comédia"),
    CRIME("Crime"),
    DOCUMENTARY("Documentário"),
    DRAMA("Drama"),
    SPORTS("Esportes"),
    FANTASY("Fantasia"),
    FAITH("Fé e espiritualidade"),
    SCI_FI("Ficção científica"),
    FOREIGN("Filmes estrangeiros"),
    WAR("Guerra"),
    HORROR("Horror"),
    INDIE("Independentes"),
    FAMILY("Infantis e família"),
    LGBTQ("LGBTQ+"),
    MYSTERY("Mistério"),
    MUSICAL("Musical"),
    MUSIC("Música e musicais"),
    ROMANCE("Romance"),
    SUSPENSE("Suspense"),
    TERROR("Terror"),
    THRILLER("Thriller"),
    WESTERN("Western");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
