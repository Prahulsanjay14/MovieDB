package io.github.prahulsanjay14.moviedb;

import java.util.List;

public record MoviePage(List<MovieResponse> items, int page, int size,
                        long totalItems, int totalPages) {}
