package com.phagematch.infrastructure.persistence.audit;

import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JpaAuditConfig {

    @Bean
    public HibernatePropertiesCustomizer auditInterceptorCustomizer(
        AuditLogHibernateInterceptor auditLogInterceptor
    ) {
        return hibernateProperties ->
            hibernateProperties.put("hibernate.session_factory.interceptor", auditLogInterceptor);
    }
}
