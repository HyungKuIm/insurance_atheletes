package com.oraclejava.insurance_atheletes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.datatype.hibernate7.Hibernate7Module;

@Configuration
public class JacksonConfig {

    @Bean
    public Hibernate7Module hibernate7Module() {
        Hibernate7Module module = new Hibernate7Module();

        module.disable(
                Hibernate7Module.Feature.FORCE_LAZY_LOADING
        );

        return module;
    }
}
