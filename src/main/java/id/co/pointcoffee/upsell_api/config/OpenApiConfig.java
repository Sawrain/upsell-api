package id.co.pointcoffee.upsell_api.config;


import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Smart Upsell API")
                .version("v1")
                .description("Saran add-on sederhana untuk Point Coffee/KLIK"));
    }
}
