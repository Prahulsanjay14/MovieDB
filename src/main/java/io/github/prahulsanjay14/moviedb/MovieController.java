package io.github.prahulsanjay14.moviedb;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService service;

    MovieController(MovieService service) {
        this.service = service;
    }

    @GetMapping
    public MoviePage list(@RequestParam(defaultValue = "") @Size(max = 150) String q,
                          @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
                          @RequestParam(defaultValue = "12") @Min(1) @Max(100) int size) {
        return service.list(q, page, size);
    }

    @GetMapping("/{id}")
    public MovieResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest input) {
        var movie = service.create(input);
        return ResponseEntity.created(URI.create("/api/movies/" + movie.id())).body(movie);
    }

    @PutMapping("/{id}")
    public MovieResponse replace(@PathVariable long id, @Valid @RequestBody MovieRequest input) {
        return service.replace(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
