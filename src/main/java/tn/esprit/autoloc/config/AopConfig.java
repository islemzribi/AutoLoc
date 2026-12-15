package tn.esprit.autoloc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Active la création des proxys Spring AOP pour les aspects annotés @Aspect.
 */
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
}
