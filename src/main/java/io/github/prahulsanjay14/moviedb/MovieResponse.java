package io.github.prahulsanjay14.moviedb;

import java.math.BigDecimal;

public record MovieResponse(Long id, String title, String director, String genre,
                            int releaseYear, BigDecimal rating) {
    static MovieResponse from(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDirector(),
                movie.getGenre(), movie.getReleaseYear(), movie.getRating());
    }
}
