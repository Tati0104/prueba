// src/main/java/com/tienda/seguridadelectronica/config/DatabaseConfig.java
package com.tienda.seguridadelectronica.config;

import io.r2dbc.mysql.MySqlConnectionConfiguration;
import io.r2dbc.mysql.MySqlConnectionFactory;
import io.r2dbc.pool.ConnectionPool;
import io.r2dbc.pool.ConnectionPoolConfiguration;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import java.time.Duration;

@Configuration
@EnableR2dbcRepositories(basePackages = "com.tienda.seguridadelectronica.repository")
public class DatabaseConfig extends AbstractR2dbcConfiguration {

    @Value("${spring.r2dbc.url:r2dbc:mysql://localhost:3306/tienda_seguridad}")
    private String url;

    @Value("${spring.r2dbc.username:root}")
    private String username;

    @Value("${spring.r2dbc.password:}")
    private String password;

    @Override
    @Bean
    public ConnectionFactory connectionFactory() {
        // Configuración de conexión MySQL
        MySqlConnectionConfiguration configuration = MySqlConnectionConfiguration.builder()
                .host("localhost")
                .port(3306)
                .username(username)
                .password(password)
                .database("tienda_seguridad")
                .build();

        // Crear factory de conexión
        MySqlConnectionFactory factory = MySqlConnectionFactory.from(configuration);

        // Configuración del pool de conexiones
        ConnectionPoolConfiguration poolConfiguration = ConnectionPoolConfiguration.builder(factory)
                .maxIdleTime(Duration.ofMinutes(30))
                .initialSize(10)
                .maxSize(20)
                .maxCreateConnectionTime(Duration.ofSeconds(5))
                .maxAcquireTime(Duration.ofSeconds(5))
                .build();

        return new ConnectionPool(poolConfiguration);
    }
}

// src/main/java/com/tienda/seguridadelectronica/SeguridadElectronicaApplication.java
package com.tienda.seguridadelectronica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@SpringBootApplication
@EnableR2dbcRepositories
public class SeguridadElectronicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeguridadElectronicaApplication.class, args);
        System.out.println("🚀 API de Seguridad Electrónica iniciada correctamente!");
        System.out.println("📖 Documentación disponible en: http://localhost:8080");
        System.out.println("🔍 Prueba los endpoints con Postman");
    }
}