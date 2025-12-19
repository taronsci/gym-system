package com.gym.spring_core;

import com.gym.spring_core.config.ApplicationConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;


public class GymApplication implements WebApplicationInitializer {

    public void onStartup(ServletContext servletContext) {
        System.out.println("Starting Gym Spring Core Application...");
        AnnotationConfigWebApplicationContext ctx = new AnnotationConfigWebApplicationContext();
        ctx.register(ApplicationConfig.class);

        ServletRegistration.Dynamic servlet =
                servletContext.addServlet("dispatcher", new DispatcherServlet(ctx));

        servlet.setLoadOnStartup(1);
        servlet.addMapping("/");

        System.out.println("DispatcherServlet registered successfully");
    }
}
