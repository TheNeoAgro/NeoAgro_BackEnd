package com.neo.neoagro.config;

import com.neo.neoagro.services.ConviteAcessoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
public class AcessoInicialConfig {
    @Bean
    ApplicationRunner prepararAcessoInicial(ConviteAcessoService convites,
        @Value("${neoagro.acesso.inicial-email:${NEOAGRO_INICIAL_EMAIL:}}") String email,
        @Value("${neoagro.acesso.inicial-codigo:${NEOAGRO_INICIAL_CODIGO:}}") String codigo) {
        return args -> convites.inicializar(email, codigo);
    }
}
