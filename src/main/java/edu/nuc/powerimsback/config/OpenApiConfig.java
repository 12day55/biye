package edu.nuc.powerimsback.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI powerImsOpenApi() {
        return new OpenAPI()
            .info(new Info().title("Power IMS Backend API").version("v1.0.0").description("电厂智能管理系统后端接口"))
            .addSecurityItem(new SecurityRequirement().addList("Authorization"))
            .components(new Components().addSecuritySchemes("Authorization",
                new SecurityScheme().name("Authorization").type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)));
    }
}
