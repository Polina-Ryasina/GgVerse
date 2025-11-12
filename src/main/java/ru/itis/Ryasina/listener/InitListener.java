package ru.itis.Ryasina.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.repositories.interfaces.*;
import ru.itis.Ryasina.repositories.jdbc.*;
import ru.itis.Ryasina.services.impl.*;
import ru.itis.Ryasina.services.interfaces.*;
import ru.itis.Ryasina.util.CloudinaryUtil;
import ru.itis.Ryasina.util.ConnectionPool;
import ru.itis.Ryasina.util.DefaultAvatarUtil;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.UUID;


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

            CloudinaryUtil cloudinaryUtil = new CloudinaryUtil(
                    prop.getProperty("cloud_name"),
                    prop.getProperty("api_key"),
                    prop.getProperty("api_secret")
            );

            GenreRepo genreRepo = new JdbcGenreRepo(pool);
            UserRepo userRepo = new JdbcUserRepo(pool);
            GameRepo gameRepo = new JdbcGameRepo(pool);
            ReviewRepo reviewRepo = new JdbcReviewRepo(pool);
            FavouriteRepo favouriteRepo = new JdbcFavouriteRepo(pool);
            UserService userService = new UserServiceImpl(userRepo);
            GameService gameService = new GameServiceImpl(gameRepo, reviewRepo, favouriteRepo);
            ReviewService reviewService = new ReviewServiceImpl(reviewRepo);
            FavouriteService favouriteService = new FavouriteServiceImpl(favouriteRepo);
            GenreService genreService = new GenreServiceImpl(genreRepo);

            sce.getServletContext().setAttribute("userService", userService);
            sce.getServletContext().setAttribute("gameService", gameService);
            sce.getServletContext().setAttribute("genreService", genreService);
            sce.getServletContext().setAttribute("reviewService", reviewService);
            sce.getServletContext().setAttribute("favouriteService", favouriteService);
            sce.getServletContext().setAttribute("cloudinaryUtil", cloudinaryUtil);

            String salt = UUID.randomUUID().toString();

            if (userRepo.findByLogin(prop.getProperty("admin_login")) == null) {
                User admin = new User("Admin",
                        prop.getProperty("admin_login"),
                        UserServiceImpl.getPasswordHash(prop.getProperty("admin_password") + salt),
                        salt,
                        "ADMIN",
                        DefaultAvatarUtil.chooseDefaultAvatar(),
                        null,
                        LocalDateTime.now());
                userRepo.create(admin);
            }

/** Импорт игр в базу данных с использованием API */
//            try {
//                String apiKey = prop.getProperty("rawg.api.key");
//                GameImportService gameImporter = new GameImportServiceImpl(pool, gameRepo, genreRepo, apiKey);
//                gameImporter.importGamesIfEmpty();
//                System.out.println("Каталог игр успешно импортирован");
//            } catch (Exception e) {
//                e.printStackTrace();
//            }

        } catch (IOException | SQLException e) {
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
