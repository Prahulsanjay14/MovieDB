package io.github.prahulsanjay14.moviedb;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record MovieRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 100) String director,
        @NotBlank @Size(max = 60) String genre,
        @NotNull @Min(1888) @Max(2100) Integer releaseYear,
        @NotNull @DecimalMin("0") @DecimalMax("10")
        @Digits(integer = 2, fraction = 1) BigDecimal rating
) {}
