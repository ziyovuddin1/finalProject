package uz.pdp.springbootecommerce.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "JWT";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                );
    }

    private Info apiInfo() {
        return new Info()
                .title("E-commerce API")
                .description("""
                        Ecommerce is an online e-commerce app which provides the facility for online shopping from any location.
                        A backend API project for the E-commerce website developed using Java and Spring Framework.
                        
                        Author: Ozodbek Umurzoqov, Ziyodullayev Ziyovuddin
                        
                        Project Link: https://github.com/ziyovuddin1/finalProject
                        """)
                .version("1.0")
                .contact(new Contact()
                        .name("ziyoziyodullayev")
                        .url("https://github.com/ziyovuddin1/finalProject")
                        .email("ziyoziyodullayev@gmail.com")
                );
    }
}
