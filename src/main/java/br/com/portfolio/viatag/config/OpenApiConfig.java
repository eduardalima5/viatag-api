
package br.com.portfolio.viatag.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI viaTagOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ViaTag API")
                        .version("1.0.0")
                        .description("""
                                API REST para gestao de TAGs de pedagio.

                                Funcionalidades:
                                - Cadastro de veiculos e TAGs
                                - Ativacao de TAGs
                                - Carteiras digitais
                                - Recargas e pagamentos simulados
                                - Historico de movimentacoes
                                - Recarga automatica
                                - Idempotencia financeira

                                Projeto independente de portfolio
                                desenvolvido com Java e Spring Boot.

                                Nao realiza transacoes financeiras reais.
                                """));
    }
}
