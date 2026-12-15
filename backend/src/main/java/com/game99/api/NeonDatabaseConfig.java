package com.game99.api;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration
@Profile("prod")
public class NeonDatabaseConfig {

    private String decode(String value) {
        return URLDecoder.decode(
            value.replace("+", "%2B"),
            StandardCharsets.UTF_8
        );
    }

    @Bean
    public DataSource dataSource(Environment environment) {
        String connection = environment.getRequiredProperty(
            "GAME99_DATABASE_DATABASE_URL"
        ).trim();

        URI uri = URI.create(connection);

        if (!"postgresql".equalsIgnoreCase(uri.getScheme())
                && !"postgres".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalStateException(
                "Neon connection must use a PostgreSQL URI."
            );
        }

        String userInfo = uri.getRawUserInfo();
        if (userInfo == null || !userInfo.contains(":")) {
            throw new IllegalStateException(
                "Neon connection URI is missing credentials."
            );
        }

        String[] credentials = userInfo.split(":", 2);

        String host = uri.getHost();
        if (host == null) {
            throw new IllegalStateException(
                "Neon connection URI is missing its host."
            );
        }

        int port = uri.getPort() == -1 ? 5432 : uri.getPort();
        String database = uri.getRawPath();

        if (database == null || database.length() < 2) {
            throw new IllegalStateException(
                "Neon connection URI is missing its database name."
            );
        }

        String query = uri.getRawQuery();
        if (query == null || !query.matches(".*(?:^|&)sslmode=.*")) {
            query = (query == null || query.isEmpty())
                ? "sslmode=require"
                : query + "&sslmode=require";
        }

        String jdbcUrl = "jdbc:postgresql://" + host + ":" + port
            + database + "?" + query;

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(decode(credentials[0]));
        config.setPassword(decode(credentials[1]));
        config.setMaximumPoolSize(5);
        config.setConnectionTimeout(30000);

        return new HikariDataSource(config);
    }
}