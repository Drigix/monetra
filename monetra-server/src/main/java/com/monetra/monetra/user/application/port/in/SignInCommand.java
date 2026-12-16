package com.monetra.monetra.user.application.port.in;

public record SignInCommand(String username, String rawPassword) {

    @Override
    public String toString() {
        return "SignInCommand[username=" + username + "]";
    }
}
