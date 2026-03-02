package com.anmolnar.fhirtest.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServletConfig {

    @Bean
    public ServletRegistrationBean<FhirRestServlet> fhirServletRegistration(FhirRestServlet fhirRestServlet) {
        ServletRegistrationBean<FhirRestServlet> registration = new ServletRegistrationBean<>(fhirRestServlet, "/fhir/r4/*");
        registration.setName("FhirRestServlet");
        registration.setLoadOnStartup(1);
        return registration;
    }
}

