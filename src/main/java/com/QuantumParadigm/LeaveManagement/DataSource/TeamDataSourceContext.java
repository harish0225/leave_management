package com.QuantumParadigm.LeaveManagement.DataSource;

import com.QuantumParadigm.LeaveManagement.Enums.Department;

/**
 * Thread-local holder. Before any call to TeamMemberRepository,
 * set the department here so the router picks the right DB.
 *
 * Usage pattern (always clear in finally block):
 *   TeamDataSourceContext.set(Department.IT_TEAM);
 *   try { teamMemberRepository.findByIsActiveTrue(); }
 *   finally { TeamDataSourceContext.clear(); }
 */
public class TeamDataSourceContext {
    private static final ThreadLocal<Department> CTX = new ThreadLocal<>();
    public static void set(Department dept) { CTX.set(dept); }
    public static Department get()          { return CTX.get(); }
    public static void clear()              { CTX.remove(); }
}

