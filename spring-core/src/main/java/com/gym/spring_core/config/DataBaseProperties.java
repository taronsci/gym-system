package com.gym.spring_core.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class DataBaseProperties {

    private final String url;
    private final String username;
    private final String password;
    private final String driver;
    private final String dialect;
    private final String hbm2ddlAuto;
    private final String showSql;

    public DataBaseProperties(@Value("${jdbc.url}") String url,
                              @Value("${jdbc.username}") String username,
                              @Value("${jdbc.password}") String password,
                              @Value("${jdbc.driver}") String driver,
                              @Value("${hibernate.dialect}") String dialect,
                              @Value("${hibernate.hbm2ddl.auto}") String hbm2ddlAuto,
                              @Value("${hibernate.show_sql}") String showSql) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.driver = driver;
        this.dialect = dialect;
        this.hbm2ddlAuto = hbm2ddlAuto;
        this.showSql = showSql;
    }
}
