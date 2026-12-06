package com.geekyhacker.httpexchange;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;

@Configuration(proxyBeanMethods = false)
public class CatalogClientConfig {

    @Bean
    RestClientHttpServiceGroupConfigurer catalogGroupConfigurer() {
        return groups -> groups.filterByName("catalog")
                .forEachClient((group, builder) -> builder.defaultHeader("X-Api-Key", "demo-key"));
    }
}
