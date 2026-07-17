package com.talep.data.migration.talep.config;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppDataSourceProperties {

    private String jdbcUrl;
    private String username;
    private String password;
    private String driverClassName;
}
