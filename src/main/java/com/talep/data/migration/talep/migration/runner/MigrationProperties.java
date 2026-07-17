package com.talep.data.migration.talep.migration.runner;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "migration")
public class MigrationProperties {

    private boolean enabled;
    private String target = "none";
    private int chunkSize = 500;
}
