package uz.pdp.springbootecommerce.bot.enums;

import lombok.Getter;

@Getter
public enum PhotosEnum {
    CATEGORY_DEFAULT("DEFAULT_CATEGORY", "img.png"),
    ELECTRONICS("Electronics", "Electronics.jpeg"),
    SMARTPHONES("Smartphones", "Smartphones.jpeg"),
    SAMSUNG("Samsung phones", "Samsung phones.jpeg"),
    APPLE("Apple phones", "Apple phones.jpeg"),
    LAPTOPS("Laptops", "Laptops.jpeg"),
    HP("HP laptops", "HP laptops.jpeg"),
    DELL("Dell laptops", "Dell laptops.jpeg"),
    TOYS("Toys", "Toys.jpeg"),
    DOLLS("Dolls", "Dolls.jpeg"),
    BABY("Baby dolls", "Baby dolls.jpeg"),
    FASHION("Fashion dolls", "Fashion dolls.jpeg"),
    TEDDIES("Teddies", "Teddies.jpeg"),
    CLASSIC("Classic teddies", "Classic teddies.jpeg"),
    COLLECTIBLE("Collectible teddies", "Collectible teddies.jpeg"),
    SPORT("Sport tools", "Sport tools.jpeg"),
    RACKETS("Rackets", "Rackets.jpeg"),
    TENNIS("Tennis Rackets", "Tennis Rackets.jpeg"),
    BADMINTON("Badminton Rackets", "Badminton Rackets.jpeg"),
    BALLS("Balls", "Balls.jpeg"),
    FOOTBALL("Football Balls", "Football Balls.jpeg"),
    BASKETBALL("Basketball Balls", "Basketball Balls.jpeg");

    private static final String BASE_URL = "templates/finalproject/";

    private final String name;
    private final String url;

    PhotosEnum(String name, String url) {
        this.name = name;
        this.url = BASE_URL + url;
    }
    public static PhotosEnum getByCategoryName(String categoryName) {
        for (PhotosEnum p : values()) {
            if (p.getName().equalsIgnoreCase(categoryName)) {
                return p;
            }
        }
        return CATEGORY_DEFAULT;
    }
}