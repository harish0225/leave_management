package com.QuantumParadigm.LeaveManagement.DataSource;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * Spring calls determineCurrentLookupKey() before every JDBC connection.
 * We return the Department enum from the thread-local → routed to that team DB.
 */
public class TeamDataSourceRouter extends AbstractRoutingDataSource {
    @Override
    protected Object determineCurrentLookupKey() {
        return TeamDataSourceContext.get();
    }
}