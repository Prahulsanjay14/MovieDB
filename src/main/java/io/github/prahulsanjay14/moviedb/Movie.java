package io.github.prahulsanjay14.moviedb;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "movies")
class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 100)
    private String director;

    @Column(nullable = false, length = 60)
    private String genre;

    @Column(nullable = false)
    private int releaseYear;

    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal rating;

    protected Movie() {}

    Movie(MovieRequest input) {
        apply(input);
    }

    void apply(MovieRequest input) {
        title = input.title().strip();
        director = input.director().strip();
        genre = input.genre().strip();
        releaseYear = input.releaseYear();
        rating = input.rating();
    }

    Long getId() { return id; }
    String getTitle() { return title; }
    String getDirector() { return director; }
    String getGenre() { return genre; }
    int getReleaseYear() { return releaseYear; }
    BigDecimal getRating() { return rating; }
}
