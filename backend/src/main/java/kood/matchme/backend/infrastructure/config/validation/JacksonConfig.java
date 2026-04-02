package kood.matchme.backend.infrastructure.config.validation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.module.SimpleModule;

@Configuration
public class JacksonConfig {

  @Bean
  public SimpleModule strictEnumModule() {
    SimpleModule module = new SimpleModule();
    module.setDeserializerModifier(new StrictEnumDeserializerModifier());
    return module;
  }

}