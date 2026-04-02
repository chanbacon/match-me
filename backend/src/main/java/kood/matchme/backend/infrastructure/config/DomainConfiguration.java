package kood.matchme.backend.infrastructure.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

import kood.matchme.backend.application.service.DomainService;

@ComponentScan(basePackages = "kood.matchme.backend", includeFilters = {
    @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = { DomainService.class }) })
@Configuration
public class DomainConfiguration {

}
