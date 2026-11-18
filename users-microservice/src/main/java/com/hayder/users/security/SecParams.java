package com.hayder.users.security;

public interface SecParams {
    public static final long EXP_TIME = 10 * 24 * 60 * 60 * 1000; // 10 jours
    public static final String SECRET = "hayder@locationvoiture.com"; // Cle secrete partagee avec locationvoiture
    public static final String PREFIX = "Bearer ";
}
