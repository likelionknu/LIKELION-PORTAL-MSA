package com.likelionknu.portal.common.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {

    private val authToken = "Authorization"

    private val apiAuth = SecurityScheme()
        .type(SecurityScheme.Type.HTTP)
        .`in`(SecurityScheme.In.HEADER)
        .scheme("Bearer")
        .bearerFormat("JWT")
        .name(authToken)

    @Bean
    fun openAPI(): OpenAPI {
        val info = Info()
            .title("LIKELION KNU Portal API")
            .description("멋쟁이사자처럼 강남대 포털 서비스 API 문서")
            .version("v1.0.0")

        val localServer = Server()
            .url("http://localhost:8084")
            .description("Local Server")

        val prodServer = Server()
            .url("https://portal-api.likelionknu.com")
            .description("Production Server")

        return OpenAPI()
            .info(info)
            .addServersItem(localServer)
            .addServersItem(prodServer)
            .components(Components().addSecuritySchemes(authToken, apiAuth))
            .addSecurityItem(SecurityRequirement().addList(authToken))
    }
}
