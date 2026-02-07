package fr.isen.java2.db.daos;

import static org.assertj.core.api.Assertions.assertThat;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import fr.isen.java2.db.entities.Genre;

public class GenreDaoTestCase {

    private GenreDao genreDao = new GenreDao();

    @BeforeEach
    public void initDb() throws Exception {
        Connection conn = DataSourceFactory.getDataSource().getConnection();
        Statement stmt = conn.createStatement();

        stmt.executeUpdate("DROP TABLE IF EXISTS genre");
        stmt.executeUpdate("CREATE TABLE genre (idgenre INTEGER PRIMARY KEY AUTOINCREMENT, name VARCHAR(50))");
        stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
        stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");

        stmt.close();
        conn.close();
    }

    @Test
    public void shouldListGenres() {
        List<Genre> list = genreDao.listGenres();
        assertThat(list).hasSize(2);
        assertThat(list).extracting(Genre::getName).containsExactlyInAnyOrder("Drama", "Comedy");
    }

    @Test
    public void shouldGetGenre() {
        Genre g = genreDao.getGenre("Comedy");
        assertThat(g).isNotNull();
        assertThat(g.getName()).isEqualTo("Comedy");
    }

    @Test
    public void shouldNotGetUnknownGenre() {
        Genre g = genreDao.getGenre("Unknown");
        assertThat(g).isNull();
    }

    @Test
    public void shouldAddGenre() {
        Genre newGenre = new Genre("Action");
        genreDao.addGenre(newGenre);
        
        assertThat(newGenre.getId()).isNotNull();
        
        List<Genre> list = genreDao.listGenres();
        assertThat(list).hasSize(3);
    }
}