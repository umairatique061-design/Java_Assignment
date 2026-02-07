package fr.isen.java2.db.daos;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDao {

    public List<Movie> listMovies() {
        List<Movie> list = new ArrayList<>();
        
        String sql = "SELECT m.*, g.name AS genre_name " +
                     "FROM movie m JOIN genre g ON m.genre_id = g.idgenre";
        
        try (Connection conn = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(mapMovie(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }

    public List<Movie> listMoviesByGenre(String genreName) {
        List<Movie> list = new ArrayList<>();
        
        String sql = "SELECT m.*, g.name AS genre_name " +
                     "FROM movie m JOIN genre g ON m.genre_id = g.idgenre " +
                     "WHERE g.name = ?";
        
        try (Connection conn = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, genreName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapMovie(rs));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }

    public Movie addMovie(Movie movie) {
        String sql = "INSERT INTO movie(title, release_date, genre_id, duration, director, summary) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getReleaseDate() != null ? movie.getReleaseDate().toString() : null);
            stmt.setInt(3, movie.getGenre().getId());
            stmt.setInt(4, movie.getDuration());
            stmt.setString(5, movie.getDirector());
            stmt.setString(6, movie.getSummary());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    movie.setId(rs.getInt(1));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return movie;
    }

    private Movie mapMovie(ResultSet rs) throws SQLException {
        Genre genre = new Genre(rs.getInt("genre_id"), rs.getString("genre_name"));
        
        LocalDate date = null;
        String dateStr = rs.getString("release_date");
        if (dateStr != null && !dateStr.isEmpty()) {
            date = LocalDate.parse(dateStr.substring(0, 10));
        }
        
        return new Movie(
            rs.getInt("idmovie"),
            rs.getString("title"),
            date,
            genre,
            rs.getInt("duration"),
            rs.getString("director"),
            rs.getString("summary")
        );
    }
}