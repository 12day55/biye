package edu.nuc.powerimsback.config;

import edu.nuc.powerimsback.properties.AiProperties;
import edu.nuc.powerimsback.properties.AuthProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AuthProperties.class, AiProperties.class})
public class PropertiesConfig {
}
