package kood.matchme.backend.application.service;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * A Domain Service, i.e. a feature that belongs to the domain and the
 * ubiquitous language.
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface DomainService {
}