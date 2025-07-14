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

    @GetMapping("/name/{name}")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByName(@PathVariable String name) {
        List<EmployeeResponseDTO> employees = employeeService.getEmployeeByName(name);
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(@PathVariable Long id) {
        EmployeeResponseDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @RequestBody @Valid EmployeeUpdateRequestDTO dto) {
        EmployeeResponseDTO updated = employeeService.updateEmployeeById(id, dto);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/inactive")
    public ResponseEntity<EmployeeResponseDTO> inactiveEmployee(
            @PathVariable Long id,
            @RequestBody @Valid EmployeContractDTO dto) {
        EmployeeResponseDTO updated = employeeService.inactiveEmployeeId(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployeeId(id);
        return ResponseEntity.noContent().build();
    }
}
