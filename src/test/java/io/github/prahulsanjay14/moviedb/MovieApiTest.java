package io.github.prahulsanjay14.moviedb;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieApiTest {
    private static final String API = "/api/movies";
    private static final String MOVIE = """
        {"title":"  Blue Hour  ","director":"Anu Das","genre":"Drama","releaseYear":2024,"rating":8.4}
        """;

    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired MovieRepository movies;

    @BeforeEach
    void clearDatabase() {
        movies.deleteAll();
    }

    private long createSample() throws Exception {
        var result = http.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(MOVIE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Blue Hour"))
                .andReturn().getResponse();
        long id = json.readTree(result.getContentAsString()).get("id").asLong();
        assertThat(result.getHeader("Location")).isEqualTo(API + "/" + id);
        return id;
    }

    @Test
    void createsAndPersistsAMovie() throws Exception {
        long id = createSample();
        assertThat(movies.findById(id).orElseThrow().getDirector()).isEqualTo("Anu Das");
    }

    @Test
    void readsOneMovieById() throws Exception {
        long id = createSample();
        http.perform(get(API + "/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.releaseYear").value(2024))
                .andExpect(jsonPath("$.rating").value(8.4));
    }

    @Test
    void searchesByTitleOrDirectorAndPaginates() throws Exception {
        createSample();
        http.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                .content(MOVIE.replace("Blue Hour", "Sunrise"))).andExpect(status().isCreated());
        http.perform(get(API).param("q", "BLUE")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1));
        http.perform(get(API).param("q", "das").param("size", "1").param("page", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items[0].title").value("Blue Hour"));
        http.perform(get(API).param("size", "101")).andExpect(status().isBadRequest());
    }

    @Test
    void replacesAnExistingMovieInPlace() throws Exception {
        long id = createSample();
        http.perform(put(API + "/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(MOVIE.replace("8.4", "9.0")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        http.perform(get(API + "/" + id)).andExpect(jsonPath("$.rating").value(9.0));
        assertThat(movies.count()).isOne();
    }

    @Test
    void deletesThenReturnsNotFound() throws Exception {
        String path = API + "/" + createSample();
        http.perform(delete(path)).andExpect(status().isNoContent());
        http.perform(get(path)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        http.perform(delete(path)).andExpect(status().isNotFound());
        http.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(MOVIE))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidFieldsAndUnexpectedJson() throws Exception {
        http.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(MOVIE.replace("Blue Hour", " ").replace("8.4", "11")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.rating").exists());
        for (String payload : new String[]{"{", MOVIE.replace("2024", "2024.5"),
                MOVIE.replace("{", "{\"id\":99,")}) {
            http.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isBadRequest());
        }
        assertThat(movies.count()).isZero();
    }
}
