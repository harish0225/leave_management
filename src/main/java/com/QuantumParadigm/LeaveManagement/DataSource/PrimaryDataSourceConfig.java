package com.QuantumParadigm.LeaveManagement.DataSource;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories(
    basePackages          = "com.QuantumParadigm.LeaveManagement.Repository",
    excludeFilters        = @ComponentScan.Filter(
        type    = FilterType.REGEX,
        pattern = ".*TeamMemberRepository"
    ),
    entityManagerFactoryRef = "entityManagerFactory",
    transactionManagerRef   = "transactionManager"
)
public class PrimaryDataSourceConfig {

    @Primary
    @Bean(name = "primaryDataSourceProperties")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSourceProperties primaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "primaryDataSource")
    public DataSource primaryDataSource(
            @Qualifier("primaryDataSourceProperties") DataSourceProperties props) {
        return props.initializeDataSourceBuilder().build();
    }

    @Primary
    @Bean(name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("primaryDataSource") DataSource primaryDataSource) {
        return builder
            .dataSource(primaryDataSource)
            // ✅ FIX: Use class references — Spring resolves these directly, no string issues.
            // TeamMember.class is deliberately NOT listed here so it belongs ONLY to teamEntityManagerFactory.
            .packages(
                com.QuantumParadigm.LeaveManagement.Entity.Attendence.class,
                com.QuantumParadigm.LeaveManagement.Entity.Employee.class,
                com.QuantumParadigm.LeaveManagement.Entity.LeaveBalance.class,
                com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest.class,
                com.QuantumParadigm.LeaveManagement.Entity.NationalHoliday.class
            )
            .persistenceUnit("primary")
            .build();
    }

    @Primary
    @Bean(name = "transactionManager")
    public PlatformTransactionManager transactionManager(
            @Qualifier("entityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}