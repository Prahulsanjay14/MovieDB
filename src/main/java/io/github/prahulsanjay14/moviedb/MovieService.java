package io.github.prahulsanjay14.moviedb;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MovieService {
    private final MovieRepository movies;

    MovieService(MovieRepository movies) {
        this.movies = movies;
    }

    public MoviePage list(String search, int page, int size) {
        String query = search.strip();
        var request = PageRequest.of(page, size, Sort.by("id").descending());
        var result = query.isEmpty() ? movies.findAll(request)
                : movies.findByTitleContainingIgnoreCaseOrDirectorContainingIgnoreCase(query, query, request);
        return new MoviePage(result.map(MovieResponse::from).getContent(), page, size,
                result.getTotalElements(), result.getTotalPages());
    }

    public MovieResponse get(long id) {
        return MovieResponse.from(requireMovie(id));
    }

    @Transactional
    public MovieResponse create(MovieRequest input) {
        return MovieResponse.from(movies.save(new Movie(input)));
    }

    @Transactional
    public MovieResponse replace(long id, MovieRequest input) {
        Movie movie = requireMovie(id);
        movie.apply(input);
        return MovieResponse.from(movie);
    }

    @Transactional
    public void delete(long id) {
        movies.delete(requireMovie(id));
    }

    private Movie requireMovie(long id) {
        return movies.findById(id).orElseThrow(() -> new MovieNotFound(id));
    }

    static final class MovieNotFound extends RuntimeException {
        MovieNotFound(long id) {
            super("Movie " + id + " was not found.");
        }
    }
}
