package br.com.raroacademy.rarohardwares.controller.employee;

import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeUpdateRequestDTO;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping()
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @RequestBody @Valid EmployeeRequestDTO dto
    ) {
        EmployeeResponseDTO saved = employeeService.createEmployee(dto);
        return ResponseEntity.ok(saved);
    }

    @GetMapping()
    public ResponseEntity<List<EmployeeResponseDTO>>getEmployee(){
        return ResponseEntity.ok(employeeService.getEmployees());
    }

    @GetMapping("/{cpf}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeByCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(employeeService.getEmployeeByCPF(cpf));
    }

    @PatchMapping("/{cpf}")
    public ResponseEntity<EmployeeResponseDTO> update(
            @PathVariable String cpf,
            @RequestBody EmployeeUpdateRequestDTO dto) {
        return ResponseEntity.ok(employeeService.updateEmployee(cpf, dto));
    }

    @DeleteMapping("/{cpf}")
    public ResponseEntity<Void> delete(@PathVariable String cpf) {
        employeeService.deleteEmployee(cpf);
        return ResponseEntity.noContent().build();
    }
}
