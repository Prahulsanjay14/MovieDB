package io.github.prahulsanjay14.moviedb;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface MovieRepository extends JpaRepository<Movie, Long> {
    Page<Movie> findByTitleContainingIgnoreCaseOrDirectorContainingIgnoreCase(
            String title, String director, Pageable pageable);
}
