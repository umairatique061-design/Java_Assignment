package fr.isen.java2.db.daos;

import static org.assertj.core.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;
import java.time.LocalDate;


public class MovieDaoTestCase {

    private MovieDao movieDao = new MovieDao();

    @BeforeEach
    public void initDb() throws Exception {
        Connection connection = DataSourceFactory.getDataSource().getConnection();
        Statement stmt = connection.createStatement();

        // Reset tables
        stmt.executeUpdate("DROP TABLE IF EXISTS movie");
        stmt.executeUpdate("DROP TABLE IF EXISTS genre");

        // Recreate schema
        stmt.executeUpdate(
            "CREATE TABLE genre (" +
            "idgenre INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name VARCHAR(50) NOT NULL)"
        );

        stmt.executeUpdate(
            "CREATE TABLE movie (" +
            "idmovie INTEGER PRIMARY KEY AUTOINCREMENT," +
            "title VARCHAR(100) NOT NULL," +
            "release_date DATETIME," +
            "genre_id INT NOT NULL," +
            "duration INT," +
            "director VARCHAR(100)," +
            "summary TEXT," +
            "FOREIGN KEY (genre_id) REFERENCES genre(idgenre))"
        );

        // Insert test data
        stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
        stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");

        stmt.executeUpdate(
            "INSERT INTO movie(idmovie,title,release_date,genre_id,duration,director,summary) " +
            "VALUES (1,'Title 1','2015-11-26',1,120,'director 1','summary 1')"
        );

        stmt.executeUpdate(
            "INSERT INTO movie(idmovie,title,release_date,genre_id,duration,director,summary) " +
            "VALUES (2,'My Title 2','2015-11-14',2,114,'director 2','summary 2')"
        );

        // ✅ FIXED LAST INSERT — it was broken in your message
        stmt.executeUpdate(
            "INSERT INTO movie(idmovie,title,release_date,genre_id,duration,director,summary) " +
            "VALUES (3,'Third title','2015-12-12',2,176,'director 3','summary 3')"
        );

        stmt.close();
        connection.close();
    }

    @Test
    public void shouldListMovies() {
        List<Movie> movies = movieDao.listMovies();
        assertThat(movies).hasSize(3);
    }

    @Test
    public void shouldListMoviesByGenre() {
        List<Movie> movies = movieDao.listMoviesByGenre("Comedy");
        assertThat(movies).hasSize(2);
    }

    @Test
    public void shouldAddMovie() throws Exception {
        Movie m = new Movie();
        m.setTitle("New Movie");
        m.setDirector("Me");
        m.setDuration(100);
        m.setSummary("Summary here");
        m.setReleaseDate(LocalDate.of(2020, 1, 1));
        m.setGenre(new Genre(1, "Drama"));

        Movie added = movieDao.addMovie(m);

        assertThat(added.getId()).isNotNull();
        assertThat(added.getTitle()).isEqualTo("New Movie");
    }
}
