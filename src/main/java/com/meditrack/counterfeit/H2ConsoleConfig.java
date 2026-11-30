package com.meditrack.counterfeit;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.h2.server.web.JakartaWebServlet; // Ensures Jakarta EE 11 / Spring Boot 4 compatibility

@Configuration
public class H2ConsoleConfig {

    @Bean
    public ServletRegistrationBean<JakartaWebServlet> h2ConsoleServletRegistration() {
        // Manually instantiate and register H2's Web Administration Servlet
        ServletRegistrationBean<JakartaWebServlet> registration =
                new ServletRegistrationBean<>(new JakartaWebServlet(), "/h2-console/*");

        // Load configurations into the servlet initialization context parameters
        registration.addInitParameter("webAllowOthers", "true");
        return registration;
    }
}
