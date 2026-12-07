package com.example.week_recipe.model;

public interface LoginModel {
    String login(String email,String password);
    String register(String email,String password);
    void addAccountInfo(String email,String password,String userName);
    // Log in with an e-mail that Google has already verified (Google Sign-In),
    // creating the local account on first sign-in. No local password check.
    void loginByGoogle(String email, String userName);
}
