package com.gradlemedium207.config.database;

import com.gradlemedium207.config.properties.ApplicationProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Database configuration class that sets up data sources, transaction management, 
 * and JPA configuration for the application.
 */
@Configuration
@EnableTransactionManagement
public class DatabaseConfiguration {

    private static final Logger logger = Logger.getLogger(DatabaseConfiguration.class.getName());
    
    private final ApplicationProperties applicationProperties;

    /**
     * Constructor with ApplicationProperties dependency injection
     * 
     * @param applicationProperties Application properties for database configuration
     */
    @Autowired
    public DatabaseConfiguration(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
        logger.info("Initializing Database Configuration");
    }

    /**
     * Creates and configures the main data source bean
     * 
     * @return Configured DataSource
     */
    @Bean
    public DataSource dataSource() {
        logger.info("Setting up database connection to: " + applicationProperties.getDatabaseUrl());
        
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(applicationProperties.getDatabaseUrl());
        dataSource.setUsername(applicationProperties.getDatabaseUsername());
        dataSource.setPassword(applicationProperties.getDatabasePassword());
        
        // The driver class will be automatically detected from the JDBC URL in most cases,
        // but can be explicitly set if needed
        // dataSource.setDriverClassName("com.mysql.jdbc.Driver");
        
        return dataSource;
    }

    /**
     * Creates the entity manager factory bean
     * 
     * @param dataSource The data source to be used
     * @return Configured EntityManagerFactory bean
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        
        // Specify the base packages to scan for entity classes
        em.setPackagesToScan(
            "com.gradlemedium207.usermanagement.entity", 
            "com.gradlemedium207.productcatalog.entity", 
            "com.gradlemedium207.orderprocessing.entity",
            "com.gradlemedium207.paymentgateway.entity"
        );

        // Configure the JPA vendor adapter
        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        
        // Configure Hibernate properties
        Properties properties = new Properties();
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL5InnoDBDialect");
        properties.setProperty("hibernate.hbm2ddl.auto", "update");
        properties.setProperty("hibernate.show_sql", "false");
        properties.setProperty("hibernate.format_sql", "true");
        
        // TODO: Make these properties configurable via application.yml
        properties.setProperty("hibernate.connection.pool_size", "10");
        properties.setProperty("hibernate.connection.timeout", "30000");
        
        em.setJpaProperties(properties);

        logger.info("Configured EntityManagerFactory with JPA/Hibernate properties");
        return em;
    }

    /**
     * Creates the transaction manager
     * 
     * @param entityManagerFactory The entity manager factory to use
     * @return Configured PlatformTransactionManager
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        
        // FIXME: Consider using a more robust transaction manager for production environments
        // such as one with distributed transaction capabilities if needed
        
        logger.info("Configured JPA Transaction Manager");
        return transactionManager;
    }

    /**
     * Exception translation post-processor to convert JPA exceptions to Spring's DAO exception hierarchy
     * 
     * @return PersistenceExceptionTranslationPostProcessor
     */
    @Bean
    public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
        return new PersistenceExceptionTranslationPostProcessor();
    }
}