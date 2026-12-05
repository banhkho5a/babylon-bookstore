package com.babylon.web;

import com.babylon.model.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Text formatting the pages share: dates, money, ratings, and cover style names. */
public final class Format {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

    public String date(LocalDate date) {
        return date == null ? "" : DATE.format(date);
    }

    public String money(BigDecimal amount) {
        return amount == null ? "" : "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public String plural(long count, String one, String many) {
        return count + " " + (count == 1 ? one : many);
    }

    public String initials(User user) {
        if (user == null) {
            return "";
        }
        return (first(user.getFirstName()) + first(user.getLastName())).toUpperCase(Locale.US);
    }

    /** "4.5" for a rated book, "New" when nobody has reviewed it. */
    public String average(BigDecimal rating) {
        return rating == null ? "New" : rating.setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    /** How many of the five stars to fill. */
    public int stars(BigDecimal rating) {
        return rating == null ? 0 : rating.setScale(0, RoundingMode.HALF_UP).intValue();
    }

    /** "Science Fiction" becomes "science-fiction", the suffix of a cover colour class. */
    public String slug(String genre) {
        return genre == null ? "" : genre.trim().toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "-");
    }

    public String payment(String method) {
        return "paypal".equals(method) ? "PayPal" : "Card";
    }

    private static String first(String name) {
        return name == null || name.isBlank() ? "" : name.trim().substring(0, 1);
    }
}
