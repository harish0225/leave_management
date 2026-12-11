package com.QuantumParadigm.LeaveManagement.DataSource;

import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.QuantumParadigm.LeaveManagement.Entity.team.TeamMember;
import com.QuantumParadigm.LeaveManagement.Enums.Department;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableJpaRepositories(
    basePackages            = "com.QuantumParadigm.LeaveManagement.Repository.team",
    entityManagerFactoryRef = "teamEntityManagerFactory",
    transactionManagerRef   = "teamTransactionManager"
)
public class TeamDataSourceConfig {

    @Value("${team.ds.it.url}")      private String itUrl;
    @Value("${team.ds.it.username}") private String itUser;
    @Value("${team.ds.it.password}") private String itPass;

    @Value("${team.ds.design.url}")      private String designUrl;
    @Value("${team.ds.design.username}") private String designUser;
    @Value("${team.ds.design.password}") private String designPass;

    @Value("${team.ds.production.url}")      private String prodUrl;
    @Value("${team.ds.production.username}") private String prodUser;
    @Value("${team.ds.production.password}") private String prodPass;

    @Value("${team.ds.marketing.url}")      private String mktUrl;
    @Value("${team.ds.marketing.username}") private String mktUser;
    @Value("${team.ds.marketing.password}") private String mktPass;

    @Value("${team.ds.hr.url}")      private String hrUrl;
    @Value("${team.ds.hr.username}") private String hrUser;
    @Value("${team.ds.hr.password}") private String hrPass;

    @Value("${team.ds.accounts.url}")      private String accUrl;
    @Value("${team.ds.accounts.username}") private String accUser;
    @Value("${team.ds.accounts.password}") private String accPass;

    private DataSource ds(String url, String user, String pass) {
        return DataSourceBuilder.create()
                .url(url).username(user).password(pass)
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
    }

    @Bean(name = "teamDataSource")
    public DataSource teamDataSource() {
        Map<Object, Object> map = new HashMap<>();
        map.put(Department.IT_TEAM,              ds(itUrl,     itUser,     itPass));
        map.put(Department.DESIGN_TEAM,          ds(designUrl, designUser, designPass));
        map.put(Department.PRODUCTION_TEAM,      ds(prodUrl,   prodUser,   prodPass));
        map.put(Department.SALES_MARKETING_TEAM, ds(mktUrl,    mktUser,    mktPass));
        map.put(Department.HR_TEAM,              ds(hrUrl,     hrUser,     hrPass));
        map.put(Department.ACCOUNTS_TEAM,        ds(accUrl,    accUser,    accPass));

        TeamDataSourceRouter router = new TeamDataSourceRouter();
        router.setTargetDataSources(map);
        router.setDefaultTargetDataSource(ds(itUrl, itUser, itPass));
        router.afterPropertiesSet();

        return new LazyConnectionDataSourceProxy(router);
    }

    @Bean(name = "teamEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean teamEntityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(teamDataSource());

        // ✅ FIX: Use class reference instead of string — guaranteed to find TeamMember
        // regardless of case sensitivity on any OS
        em.setPackagesToScan(TeamMember.class.getPackageName());

        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        em.setPersistenceUnitName("default");

        Properties props = new Properties();
        props.setProperty("hibernate.hbm2ddl.auto", "update");
        props.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        props.setProperty("hibernate.show_sql", "false");
        em.setJpaProperties(props);
        return em;
    }

    @Bean(name = "teamTransactionManager")
    public PlatformTransactionManager teamTransactionManager(
            EntityManagerFactory teamEntityManagerFactory) {
        return new JpaTransactionManager(teamEntityManagerFactory);
    }

    @Bean(name = "teamTransactionTemplate")
    public TransactionTemplate teamTransactionTemplate(
            @org.springframework.beans.factory.annotation.Qualifier("teamTransactionManager")
            PlatformTransactionManager txMgr) {
        return new TransactionTemplate(txMgr);
    }

    @jakarta.annotation.PostConstruct
    public void createTeamTablesInAllDbs() {
        String sql = """
            CREATE TABLE IF NOT EXISTS team_members (
                id BIGINT NOT NULL AUTO_INCREMENT,
                designation VARCHAR(255),
                email VARCHAR(255),
                employee_id VARCHAR(255) NOT NULL,
                is_active BIT,
                last_synced DATETIME(6),
                name VARCHAR(255) NOT NULL,
                team_department ENUM('ACCOUNTS_TEAM','ADMINISTRATION','DESIGN_TEAM',
                                     'HR_TEAM','IT_TEAM','PRODUCTION_TEAM','SALES_MARKETING_TEAM'),
                PRIMARY KEY (id),
                UNIQUE KEY UK_team_member_emp_id (employee_id)
            ) ENGINE=InnoDB
            """;

        List<DataSource> allDbs = List.of(
            ds(itUrl, itUser, itPass),
            ds(designUrl, designUser, designPass),
            ds(prodUrl, prodUser, prodPass),
            ds(mktUrl, mktUser, mktPass),
            ds(hrUrl, hrUser, hrPass),
            ds(accUrl, accUser, accPass)
        );

        for (DataSource db : allDbs) {
            try (Connection conn = db.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
                System.out.println("✅ team_members table ready in: " + conn.getCatalog());
            } catch (Exception e) {
                System.err.println("Warning: could not create team_members table: " + e.getMessage());
            }
        }
    }
}