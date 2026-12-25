package com.flashpass.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "knife4j.enable", havingValue = "true")
public class OpenApiConfig {

    @Bean
    public OpenAPI flashPassOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FlashPass API 文档")
                        .description("企业级营销发券与秒杀交易平台")
                        .version("0.0.1-SNAPSHOT"));
    }
}
