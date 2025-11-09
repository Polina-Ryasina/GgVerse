package ru.itis.Ryasina.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ru.itis.Ryasina.repositories.interfaces.*;
import ru.itis.Ryasina.repositories.jdbc.*;
import ru.itis.Ryasina.services.impl.GameImportServiceImpl;
import ru.itis.Ryasina.services.impl.GameServiceImpl;
import ru.itis.Ryasina.services.impl.UserServiceImpl;
import ru.itis.Ryasina.services.interfaces.GameImportService;
import ru.itis.Ryasina.services.interfaces.GameService;
import ru.itis.Ryasina.services.interfaces.UserService;
import ru.itis.Ryasina.util.ConnectionPool;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Properties;


@WebListener
public class InitListener implements ServletContextListener {
    private ConnectionPool pool;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            Properties prop = new Properties();
            try (InputStream input = getClass().getResourceAsStream("/application.properties")) {
                if (input == null) {
                    throw new RuntimeException("Файл application.properties не найден");
                }
                prop.load(input);
                System.out.println(prop);
            }


            pool = new ConnectionPool(
                    prop.getProperty("url"),
                    prop.getProperty("user"),
                    prop.getProperty("password")
            );
            GenreRepo genreRepo = new JdbcGenreRepo(pool);
            UserRepo userRepo = new JdbcUserRepo(pool);
            GameRepo gameRepo = new JdbcGameRepo(pool);
            ReviewRepo reviewRepo = new JdbcReviewRepo(pool);
            FavouriteRepo favouriteRepo = new JdbcFavouriteRepo(pool);
            UserService userService = new UserServiceImpl(userRepo);
            GameService gameService = new GameServiceImpl(gameRepo);

            sce.getServletContext().setAttribute("userService", userService);
            sce.getServletContext().setAttribute("gameService", gameService);

/** Импорт игр в базу данных с использованием API */
//            try {
//                String apiKey = prop.getProperty("rawg.api.key");
//                GameImportService gameImporter = new GameImportServiceImpl(pool, gameRepo, genreRepo, apiKey);
//                gameImporter.importGamesIfEmpty();
//                System.out.println("Каталог игр успешно импортирован");
//            } catch (Exception e) {
//                e.printStackTrace();
//            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (pool != null) {
            try {
                pool.closePool();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
}

