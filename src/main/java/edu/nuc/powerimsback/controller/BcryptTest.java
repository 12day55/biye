package edu.nuc.powerimsback.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "123456";
        String encoded = encoder.encode(rawPassword);
        System.out.println("正确加密后的密码：");
        System.out.println(encoded);

        // 顺便验证一下对不对
        boolean match = encoder.matches("123456", encoded);
        System.out.println("验证是否通过：" + match);
    }
}