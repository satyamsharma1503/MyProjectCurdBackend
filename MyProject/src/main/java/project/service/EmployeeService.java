package project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import project.entity.Employee;
import project.repository.EmployeeRepository;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService implements UserDetailsService {

    @Autowired
    EmployeeRepository employeeRepository;

    public Employee saveData(Employee employee) {
        return employeeRepository.save(employee);
    }

    public List<Employee> getData() {
        return employeeRepository.findAll();
    }

    public String deleteData(Long id) {
        employeeRepository.deleteById(id);
        return "Delete data successfully...";
    }

    public Optional<Employee>  getByEmailId(String email)
    {
        Optional<Employee> byEmailId = employeeRepository.findByEmailId(email);
        return byEmailId;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByEmailId(email).orElseThrow(() -> new UsernameNotFoundException("Emaild id not found"));
        return User.withUsername(employee.getEmailId())
                .password(employee.getPassword())
                .authorities(employee.getRole())
                .build();
    }
}