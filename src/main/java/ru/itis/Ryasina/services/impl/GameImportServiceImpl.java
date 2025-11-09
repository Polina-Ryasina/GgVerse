package ru.itis.Ryasina.services.impl;

import com.google.gson.*;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.repositories.interfaces.GenreRepo;
import ru.itis.Ryasina.services.interfaces.GameImportService;
import ru.itis.Ryasina.util.ConnectionPool;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

public class GameImportServiceImpl implements GameImportService {

    private final String apiKey;

    private final ConnectionPool pool;
    private final GameRepo gameRepo;
    private final GenreRepo genreRepo;

    public GameImportServiceImpl(ConnectionPool pool, GameRepo gameRepo, GenreRepo genreRepo, String apiKey) {
        this.pool = pool;
        this.gameRepo = gameRepo;
        this.genreRepo = genreRepo;
        this.apiKey = apiKey;
    }

    private String fetchJson(String apiUrl) throws Exception {
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        return json.toString();
    }

    @Override
    public void importGamesIfEmpty() {
        try {
            List<Game> existing = gameRepo.getAllGames();
            if (!existing.isEmpty()) {
                System.out.println("Игры уже есть в базе, импорт не требуется");
                return;
            }

            System.out.println("Импортируем игры...");

            String url = "https://api.rawg.io/api/games?key=" + apiKey + "&page_size=50";

            while (url != null) {
                String jsonResponse = fetchJson(url);
                JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
                JsonArray results = root.getAsJsonArray("results");

                for (JsonElement e : results) {
                    try {
                        JsonObject obj = e.getAsJsonObject();

                        String title = obj.get("name").getAsString();
                        String cover = obj.has("background_image") && !obj.get("background_image").isJsonNull()
                                ? obj.get("background_image").getAsString()
                                : null;
                        double rating = obj.has("rating") ? obj.get("rating").getAsDouble() : 0.0;
                        LocalDate releaseDate = null;
                        if (obj.has("released") && !obj.get("released").isJsonNull()) {
                            releaseDate = LocalDate.parse(obj.get("released").getAsString());
                        }

                        int gameIdRawg = obj.get("id").getAsInt();
                        Thread.sleep(1000);

                        String detailsUrl = "https://api.rawg.io/api/games/" + gameIdRawg + "?key=" + apiKey;
                        String detailsJson = fetchJson(detailsUrl);
                        JsonObject details = JsonParser.parseString(detailsJson).getAsJsonObject();

                        String description = "(Описание недоступно)";
                        if (details.has("description_raw") && !details.get("description_raw").isJsonNull()) {
                            description = details.get("description_raw").getAsString();
                        }

                        String developer = "Unknown";
                        if (details.has("developers") && details.get("developers").isJsonArray()
                                && details.getAsJsonArray("developers").size() > 0) {
                            developer = details.getAsJsonArray("developers")
                                    .get(0).getAsJsonObject()
                                    .get("name").getAsString();
                        }

                        Game game = new Game(0, title, description, developer, releaseDate, cover, rating);
                        gameRepo.create(game);

                        if (obj.has("genres")) {
                            JsonArray genres = obj.getAsJsonArray("genres");
                            for (JsonElement g : genres) {
                                String genreName = g.getAsJsonObject().get("name").getAsString();

                                Genre genre = genreRepo.findByName(genreName);
                                if (genre == null) {
                                    genreRepo.create(new Genre(0, genreName));
                                    genre = genreRepo.findByName(genreName);
                                }

                                gameRepo.addGenreToGame(game.getId(), genre.getId());
                            }
                        }

                        System.out.println("Добавлена игра: " + title);

                    } catch (Exception ex) {
                        System.err.println("Ошибка при обработке игры: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }

                // Переходим на следующую страницу, если есть
                url = root.has("next") && !root.get("next").isJsonNull() ? root.get("next").getAsString() : null;
            }

            System.out.println("Импорт всех игр завершен!");

        } catch (Exception ex) {
            System.err.println("Ошибка при импорте игр: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
