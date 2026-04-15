package com.li.picture.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pictureOpenApi() {
        return new OpenAPI().info(new Info()
            .title("Picture MCP API")
            .description("LLM 编排 + MCP 执行的图片搜索与下载接口文档")
            .version("v1.0.0")
            .contact(new Contact().name("picture-team"))
            .license(new License().name("Internal Use")));
    }
}
