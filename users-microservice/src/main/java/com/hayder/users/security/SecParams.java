package com.hayder.users.security;

public interface SecParams {
    public static final long EXP_TIME = 10 * 24 * 60 * 60 * 1000; // 10 jours

    /**
     * Cle secrete partagee avec locationvoiture.
     * Fournie par la variable d'environnement JWT_SECRET (docker-compose, CI, serveur) ;
     * la valeur de repli ne sert qu'au developpement local.
     */
    public static final String SECRET = System.getenv().getOrDefault(
            "JWT_SECRET", "dev-only-secret-change-me");

    public static final String PREFIX = "Bearer ";
}
