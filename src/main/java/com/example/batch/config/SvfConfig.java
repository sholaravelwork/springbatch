package com.example.batch.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "svf")
public class SvfConfig {

    /** mock: JSONL出力 (SVF jar不要), svf: SVF API出力 */
    private String mode = "mock";
    private String formDir;
    private String outputDir;
    private String serverHost;
    private int serverPort;
}
