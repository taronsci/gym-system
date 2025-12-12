package com.gym.spring_core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.spring_core.auth.*;
import com.gym.spring_core.interceptor.TransactionIdInterceptor;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableAspectJAutoProxy
@EnableWebMvc
@EnableTransactionManagement
@ComponentScan(basePackages = {"com.gym.spring_core", "org.springdoc"})
@PropertySource("classpath:application.properties")
@EnableJpaRepositories(basePackages = "com.gym.spring_core.repository")
public class ApplicationConfig implements WebMvcConfigurer {

    private DataBaseProperties dataBaseProperties;

    public ApplicationConfig(DataBaseProperties dataBaseProperties) {
        this.dataBaseProperties = dataBaseProperties;
    }

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setUrl(dataBaseProperties.getUrl());
        ds.setUsername(dataBaseProperties.getUsername());
        ds.setPassword(dataBaseProperties.getPassword());
        ds.setDriverClassName(dataBaseProperties.getDriver());
        return ds;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan("com.gym.spring_core.model");
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        emf.setEntityManagerFactoryInterface(EntityManagerFactory.class);

        Properties props = new java.util.Properties();
        props.put("hibernate.dialect", dataBaseProperties.getDialect());
        props.put("hibernate.hbm2ddl.auto", dataBaseProperties.getHbm2ddlAuto());
        props.put("hibernate.show_sql", dataBaseProperties.getShowSql());
        emf.setJpaProperties(props);

        return emf;
    }

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    public AuthValidator authValidator(TraineeRepository traineeRepository, TrainerRepository trainerRepository) {
        return new AuthValidator(traineeRepository, trainerRepository);
    }

    @Bean
    public AuthAspect authAspect(AuthValidator authValidator) {
        return new AuthAspect(authValidator);
    }

    @Bean
    public TraineeValidator traineeValidator(TraineeRepository traineeRepository) {
        return new TraineeValidator(traineeRepository);
    }

    @Bean
    public TraineeValidatorAspect traineeValidatorAspect(TraineeValidator traineeValidator) {
        return new TraineeValidatorAspect(traineeValidator);
    }

    @Bean
    public TrainerValidator trainerValidator(TrainerRepository trainerRepository) {
        return new TrainerValidator(trainerRepository);
    }

    @Bean
    public TrainerValidatorAspect trainerValidatorAspect(TrainerValidator trainerValidator) {
        return new TrainerValidatorAspect(trainerValidator);
    }

    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        return new MethodValidationPostProcessor();
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/swagger-ui/");

        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");

        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/");

        registry.addResourceHandler("/swagger.html")
                .addResourceLocations("/swagger.html");
    }

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new TransactionIdInterceptor());
    }

}