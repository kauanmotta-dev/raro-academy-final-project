package br.com.raroacademy.rarohardwares.controller.employee;

import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeContractDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeUpdateRequestDTO;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @RequestBody @Valid EmployeeRequestDTO dto) {
        EmployeeResponseDTO saved = employeeService.createEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
        List<EmployeeResponseDTO> employees = employeeService.getEmployees();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{cpf}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeByCpf(@PathVariable String cpf) {
        EmployeeResponseDTO employee = employeeService.getEmployeeByCPF(cpf);
        return ResponseEntity.ok(employee);
    }

    @PatchMapping("/{cpf}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable String cpf,
            @RequestBody @Valid EmployeeUpdateRequestDTO dto) {
        EmployeeResponseDTO updated = employeeService.updateEmployee(cpf, dto);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{cpf}/inactive")
    public ResponseEntity<EmployeeResponseDTO> inactiveEmployee(
            @PathVariable String cpf,
            @RequestBody @Valid EmployeContractDTO dto) {
        EmployeeResponseDTO updated = employeeService.inactiveEmployee(cpf, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{cpf}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable String cpf) {
        employeeService.deleteEmployee(cpf);
        return ResponseEntity.noContent().build();
    }
}
