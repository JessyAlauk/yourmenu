package br.com.yourmenu.order.config;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class StaffPasswordProvisioning {
    private StaffPasswordProvisioning() {}

    public static void main(String[] args) throws Exception {
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        var password = input.readLine();
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("A nonblank password must be supplied on standard input");
        }
        System.out.println(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(password));
    }
}
