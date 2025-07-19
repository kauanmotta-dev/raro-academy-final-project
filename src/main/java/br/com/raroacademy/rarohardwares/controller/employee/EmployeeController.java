package br.com.raroacademy.rarohardwares.controller.employee;

import br.com.raroacademy.rarohardwares.domain.employee.dto.*;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Endpoints for employee management")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(
        summary = "Create a new employee",
        description = "Creates an employee using the provided request data,"
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee successfully created",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "409", description = "Employee with the provided CPF already exists", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @RequestBody @Valid EmployeeRequestDTO dto) {
        EmployeeResponseDTO saved = employeeService.createEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(
            summary = "Get all employees",
            description = "Retrieves a list of all registered employees"
    )
    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class)))
    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
        List<EmployeeResponseDTO> employees = employeeService.getEmployees();
        return ResponseEntity.ok(employees);
    }

    @Operation(
            summary = "Get employees by name",
            description = "Finds employees whose name contains the provided value"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employees found successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No employee found with the provided name", content = @Content)
    })
    @GetMapping("/name/{name}")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByName(@PathVariable String name) {
        List<EmployeeResponseDTO> employees = employeeService.getEmployeeByName(name);
        return ResponseEntity.ok(employees);
    }

    @Operation(
            summary = "Get employee by ID",
            description = "Retrieves an employee using the provided ID",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee found successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(@PathVariable Long id) {
        EmployeeResponseDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @Operation(
            summary = "Replace employee data",
            description = "Replaces name, phone, required hardware and address of an employee"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully updated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @RequestBody @Valid EmployeeUpdateRequestDTO dto) {
        EmployeeResponseDTO updated = employeeService.updateEmployeeById(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(
            summary = "Reactivate employee",
            description = "Sets the contract's date for an employee, reactivate them"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully reactivated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid start date", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content)
    })
    @PatchMapping("/{id}/reactive")
    public ResponseEntity<EmployeeResponseDTO> reactiveEmployee(
            @PathVariable Long id,
            @RequestBody @Valid EmployeReactivateDTO dto) {
        EmployeeResponseDTO updated = employeeService.reactivateEmployeeId(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(
            summary = "Inactivate employee",
            description = "Sets the contract termination date for an employee, inactivating them"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully inactivated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid termination date", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content)
    })
    @PatchMapping("/{id}/inactive")
    public ResponseEntity<EmployeeResponseDTO> inactiveEmployee(
            @PathVariable Long id,
            @RequestBody @Valid EmployeInactivateDTO dto) {
        EmployeeResponseDTO updated = employeeService.inactiveEmployeeId(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(
            summary = "Delete employee",
            description = "Permanently deletes an employee by ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Cannot delete employee ID because there are related records", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id) {
        String message = employeeService.deleteEmployeeId(id);
        return ResponseEntity.ok(message);
    }
}
