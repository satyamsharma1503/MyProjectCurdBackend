package project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    Optional<Employee> findByEmailId(String email);
}
