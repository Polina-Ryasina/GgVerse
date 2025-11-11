package ru.itis.Ryasina.util;

import java.util.List;
import java.util.Random;

public class DefaultAvatarUtil {

    private static List<String> url = List.of(
            "https://res.cloudinary.com/dhprf58b7/image/upload/v1762790866/default-avatar1_x5afff.jpg",
            "https://res.cloudinary.com/dhprf58b7/image/upload/v1762790872/default-avatar3_opdp6t.jpg",
            "https://res.cloudinary.com/dhprf58b7/image/upload/v1762790872/default-avatar4_ssgdkn.jpg",
            "https://res.cloudinary.com/dhprf58b7/image/upload/v1762790875/dafelut-avatar2_psdun7.jpg");

    public static String chooseDefaultAvatar() {
        Random rand = new Random();
        return url.get(rand.nextInt(url.size()));
    }

}
