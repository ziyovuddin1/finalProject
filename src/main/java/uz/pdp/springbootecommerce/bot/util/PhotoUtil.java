package uz.pdp.springbootecommerce.bot.util;

import lombok.SneakyThrows;

import java.io.File;

public class PhotoUtil {

    @SneakyThrows
    public static File getPhoto(String url){
        return new File(url);
    }

}
