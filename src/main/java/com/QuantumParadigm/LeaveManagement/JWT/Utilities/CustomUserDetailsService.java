package com.QuantumParadigm.LeaveManagement.JWT.Utilities;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return employeeRepository.findByEmail(email)
                .map(emp -> new User(emp.getEmail(), emp.getPassword(),
                        List.of(new SimpleGrantedAuthority("ROLE_" + emp.getRole().name()))))
                .orElseThrow(() -> new UsernameNotFoundException("Not found: " + email));
    }
}