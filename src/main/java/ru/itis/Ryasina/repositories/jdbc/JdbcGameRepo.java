package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcGameRepo implements GameRepo {

    private final ConnectionPool pool;

    private static final String CREATE_GAMES_TABLE_QUERY = """
                    CREATE TABLE IF NOT EXISTS ggverse_db.games (
                        id BIGSERIAL PRIMARY KEY,
                        title VARCHAR(256) NOT NULL,
                        description TEXT,
                        developer VARCHAR(256) NOT NULL,
                        release_date DATE,
                        cover VARCHAR(256),
                        rating DOUBLE PRECISION DEFAULT 0
                    );
            """;

    private static final String CREATE_GAME_GENRE_TABLE_QUERY = """
                    CREATE TABLE IF NOT EXISTS ggverse_db.game_genre (
                        game_id BIGINT NOT NULL REFERENCES ggverse_db.games(id),
                        genre_id BIGINT NOT NULL REFERENCES ggverse_db.genres(id),
                        PRIMARY KEY (game_id, genre_id)
                    );
            """;

    private static final String INSERT_GAME_QUERY = """
                    INSERT INTO ggverse_db.games (title, description, developer, release_date, cover, rating)
                    VALUES (?, ?, ?, ?, ?, ?) RETURNING id;
            """;

    private static final String INSERT_GAME_GENRE_QUERY = """
                INSERT INTO ggverse_db.game_genre (game_id, genre_id)
                VALUES (?, ?)
                ON CONFLICT DO NOTHING;
            """;

    private static final String SELECT_ALL_GAMES_QUERY = """
                    SELECT * FROM ggverse_db.games ORDER BY release_date DESC;
            """;

    private static final String SELECT_GAME_BY_ID_QUERY = """
                    SELECT * FROM ggverse_db.games WHERE id = ?;
            """;

    private static final String UPDATE_GAME_QUERY = """
                    UPDATE ggverse_db.games
                    SET title = ?, description = ?, developer = ?, cover = ?, rating = ?
                    WHERE id = ?;
            """;

    private static final String DELETE_GAME_QUERY = """
                    DELETE FROM ggverse_db.games WHERE id = ?;
            """;

    private static final String SELECT_GENRES_BY_GAME_QUERY = """
                SELECT g.id, g.name
                FROM ggverse_db.genres g
                JOIN ggverse_db.game_genre gg ON g.id = gg.genre_id
                WHERE gg.game_id = ?;
            """;

    private static final String SELECT_PAGED_GAMES_QUERY = """
                SELECT * FROM ggverse_db.games
                ORDER BY release_date DESC
                LIMIT ? OFFSET ?;
            """;

    private static final String COUNT_GAMES_QUERY = """
                SELECT COUNT(*) FROM ggverse_db.games;
            """;

    private static final String SEARCH_PAGED_GAMES_QUERY = """
                SELECT * FROM ggverse_db.games
                WHERE LOWER(title) LIKE LOWER(?)
                ORDER BY release_date DESC
                LIMIT ? OFFSET ?;
            """;

    private static final String COUNT_SEARCH_GAMES_QUERY = """
                SELECT COUNT(*) FROM ggverse_db.games
                WHERE LOWER(title) LIKE LOWER(?);
            """;

    private static final String BASE_SELECT_GAMES_QUERY = "SELECT g.* FROM ggverse_db.games g";
    private static final String JOIN_GENRE_PART = """
                JOIN ggverse_db.game_genre gg ON g.id = gg.game_id
                JOIN ggverse_db.genres ge ON ge.id = gg.genre_id
            """;

    private static final String SQL_GET_RECOMMENDED_BY_GENRES = """
            SELECT DISTINCT g.*
            FROM ggverse_db.games g
            JOIN ggverse_db.game_genre gg ON g.id = gg.game_id
            JOIN ggverse_db.genres ge ON ge.id = gg.genre_id
            WHERE ge.name = ANY (?)
              AND g.id <> ALL (?)
            ORDER BY g.rating DESC
            LIMIT ?
            """;

    public JdbcGameRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_GAMES_TABLE_QUERY);
            statement.execute(CREATE_GAME_GENRE_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public Game findById(int id) throws SQLException {
        Connection connection = pool.getConnection();
        Game game = null;
        try (PreparedStatement statement = connection.prepareStatement(SELECT_GAME_BY_ID_QUERY)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                game = getGameFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return game;
    }

    @Override
    public void delete(int id) throws SQLException {
        Connection connection = pool.getConnection();
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement deleteGenresStmt = connection.prepareStatement(
                    "DELETE FROM ggverse_db.game_genre WHERE game_id = ?")) {
                deleteGenresStmt.setInt(1, id);
                deleteGenresStmt.executeUpdate();
            }

            try (PreparedStatement deleteGenresStmt = connection.prepareStatement(
                    "DELETE FROM ggverse_db.reviews WHERE game_id = ?")) {
                deleteGenresStmt.setInt(1, id);
                deleteGenresStmt.executeUpdate();
            }

            try (PreparedStatement deleteGenresStmt = connection.prepareStatement(
                    "DELETE FROM ggverse_db.favourites WHERE game_id = ?")) {
                deleteGenresStmt.setInt(1, id);
                deleteGenresStmt.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(DELETE_GAME_QUERY)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            connection.commit();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void create(Game game) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_GAME_QUERY)) {
            statement.setString(1, game.getTitle());
            statement.setString(2, game.getDescription());
            statement.setString(3, game.getDeveloper());
            statement.setDate(4, game.getReleaseDate() != null ? Date.valueOf(game.getReleaseDate()) : null);
            statement.setString(5, game.getCover());
            statement.setDouble(6, game.getRating());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                game.setId(resultSet.getInt(1));
            }
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void updateGame(Game game) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_GAME_QUERY)) {
            statement.setString(1, game.getTitle());
            statement.setString(2, game.getDescription());
            statement.setString(3, game.getDeveloper());
            statement.setString(4, game.getCover());
            statement.setDouble(5, game.getRating());
            statement.setInt(6, game.getId());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public List<Game> getAllGames() throws SQLException {
        Connection connection = pool.getConnection();
        List<Game> games = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL_GAMES_QUERY);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                games.add(getGameFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return games;
    }

    @Override
    public void addGenreToGame(int gameId, int genreId) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_GAME_GENRE_QUERY)) {
            statement.setInt(1, gameId);
            statement.setInt(2, genreId);
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    public List<Genre> getGenresByGameId(int gameId) throws SQLException {
        List<Genre> genres = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_GENRES_BY_GAME_QUERY)) {
            statement.setInt(1, gameId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                genres.add(new Genre(resultSet.getInt("id"), resultSet.getString("name")));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return genres;
    }

    @Override
    public List<Game> getGamesByPage(int limit, int offset) throws SQLException {
        List<Game> games = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PAGED_GAMES_QUERY)) {
            statement.setInt(1, limit);
            statement.setInt(2, offset);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                games.add(getGameFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return games;
    }

    @Override
    public int getTotalGamesCount() throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(COUNT_GAMES_QUERY);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return 0;
    }

    @Override
    public List<Game> searchGamesPaged(String query, int limit, int offset) throws SQLException {
        List<Game> games = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(SEARCH_PAGED_GAMES_QUERY)) {
            statement.setString(1, "%" + query + "%");
            statement.setInt(2, limit);
            statement.setInt(3, offset);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) games.add(getGameFromRow(resultSet));
        } finally {
            pool.releaseConnection(connection);
        }
        return games;
    }

    @Override
    public int countSearchGames(String query) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(COUNT_SEARCH_GAMES_QUERY)) {
            statement.setString(1, "%" + query + "%");
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) return resultSet.getInt(1);
        } finally {
            pool.releaseConnection(connection);
        }
        return 0;
    }

    @Override
    public List<Game> filterGamesPaged(List<String> genres, String releaseDateSort, String ratingSort, int limit, int offset) throws SQLException {
        List<Game> games = new ArrayList<>();
        Connection connection = pool.getConnection();
        try {
            StringBuilder sql = new StringBuilder(BASE_SELECT_GAMES_QUERY);
            List<Object> params = new ArrayList<>();
            boolean whereAdded = false;

            if (genres != null && !genres.isEmpty()) {
                sql.append(" ")
                        .append(JOIN_GENRE_PART)
                        .append(" WHERE ge.name IN (")
                        .append(String.join(",", genres.stream().map(g -> "?").toList()))
                        .append(") GROUP BY g.id");
                params.addAll(genres);
                whereAdded = true;
            }
            boolean needComma = false;
            if ((releaseDateSort != null && !releaseDateSort.isBlank()) || (ratingSort != null && !ratingSort.isBlank())) {
                sql.append(" ORDER BY ");
                if (releaseDateSort != null && !releaseDateSort.isBlank()) {
                    sql.append("g.release_date ").append(releaseDateSort.equalsIgnoreCase("oldest") ? "ASC" : "DESC");
                    needComma = true;
                }
                if (ratingSort != null && !ratingSort.isBlank()) {
                    if (needComma) sql.append(", ");
                    sql.append("g.rating ").append(ratingSort.equalsIgnoreCase("asc") ? "ASC" : "DESC");
                }
            } else if (!whereAdded) {
                sql.append(" ORDER BY g.release_date DESC");
            }

            sql.append(" LIMIT ? OFFSET ?");
            params.add(limit);
            params.add(offset);

            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    Object param = params.get(i);
                    if (param instanceof Integer) {
                        statement.setInt(i + 1, (Integer) param);
                    } else {
                        statement.setString(i + 1, param.toString());
                    }
                }
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        games.add(getGameFromRow(resultSet));
                    }
                }
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return games;
    }

    @Override
    public int countFilteredGames(List<String> genres, String releaseDateSort, String ratingSort) throws SQLException {
        Connection connection = pool.getConnection();
        int count = 0;
        try {
            StringBuilder sql = new StringBuilder("SELECT COUNT(DISTINCT g.id) FROM ggverse_db.games g");
            List<Object> params = new ArrayList<>();

            if (genres != null && !genres.isEmpty()) {
                sql.append(JOIN_GENRE_PART)
                        .append(" WHERE ge.name IN (")
                        .append(String.join(",", genres.stream().map(g -> "?").toList()))
                        .append(")");
                params.addAll(genres);
            }
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    statement.setString(i + 1, params.get(i).toString());
                }
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        count = resultSet.getInt(1);
                    }
                }
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return count;
    }

    @Override
    public List<Game> getRecommendedGamesByGenres(List<String> genres, List<Integer> excludedIds, int limit) throws SQLException {
        List<Game> recommendedGames = new ArrayList<>();
        Connection connection = pool.getConnection();
        try {
            try (PreparedStatement statement = connection.prepareStatement(SQL_GET_RECOMMENDED_BY_GENRES)) {
                Array genresArray = connection.createArrayOf("VARCHAR", genres.toArray());
                Array excludedArray = connection.createArrayOf("BIGINT", excludedIds.toArray());
                statement.setArray(1, genresArray);
                statement.setArray(2, excludedArray);
                statement.setInt(3, limit);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        recommendedGames.add(getGameFromRow(resultSet));
                    }
                }
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return recommendedGames;
    }


    private Game getGameFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String title = resultSet.getString("title");
        String description = resultSet.getString("description");
        String developer = resultSet.getString("developer");
        Date sqlDate = resultSet.getDate("release_date");
        LocalDate releaseDate = sqlDate != null ? sqlDate.toLocalDate() : null;
        String cover = resultSet.getString("cover");
        double rating = resultSet.getDouble("rating");
        return new Game(id, title, description, developer, releaseDate, cover, rating);
    }
}
