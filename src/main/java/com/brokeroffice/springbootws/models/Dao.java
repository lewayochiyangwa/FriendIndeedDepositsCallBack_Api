package com.brokeroffice.springbootws.models;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.sql.Connection;
import java.sql.DriverManager;

@Component
public class Dao {
    private static String url;
    private static String username;
    private static String password;

    @Value("${spring.datasource.url}")
    private String tempUrl;

    @Value("${spring.datasource.username}")
    private String tempUsername;

    @Value("${spring.datasource.password}")
    private String tempPassword;

    @PostConstruct
    public void init() {
        // Copy the injected values to static fields
        url = tempUrl;
        username = tempUsername;
        password = tempPassword;
    }





    public static  Connection connection() throws Exception {
        Connection con = DriverManager.getConnection(url, username, password);

        if (con != null) {
            System.out.println("PostgreSQL connection success");
        } else {
            System.out.println("PostgreSQL connection failed");
        }

        return con;
    }




}
