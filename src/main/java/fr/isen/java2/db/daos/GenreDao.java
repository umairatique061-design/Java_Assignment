package fr.isen.java2.db.daos;

import java.sql.*;
import java.util.*;
import fr.isen.java2.db.entities.Genre;

public class GenreDao {

    public List<Genre> listGenres() {
        List<Genre> list = new ArrayList<>();
        
        try (Connection conn = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM genre");
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(new Genre(rs.getInt("idgenre"), rs.getString("name")));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }

    public Genre getGenre(String name) {
        try (Connection conn = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM genre WHERE name = ?")) {
            
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Genre(rs.getInt("idgenre"), rs.getString("name"));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void addGenre(Genre genre) {
        try (Connection conn = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO genre(name) VALUES(?)", 
                 Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, genre.getName());
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    genre.setId(rs.getInt(1));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}