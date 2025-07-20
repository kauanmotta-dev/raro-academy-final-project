package br.com.raroacademy.rarohardwares.controller.employee;

import br.com.raroacademy.rarohardwares.domain.employee.dto.*;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Endpoints for employee management")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(
            summary = "Create a new employee",
            description = "Creates an employee using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee successfully created",

                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or CPF already exists", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(@RequestBody @Valid EmployeeRequestDTO dto) {
        log.info("POST /employees called to create a new employee with data: {}", dto);
        EmployeeResponseDTO saved = employeeService.createEmployee(dto);
        log.info("Employee created successfully with id: {}", saved.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(
            summary = "Get all employees",
            description = "Retrieves a list of all registered employees",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeResponseDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
        log.info("GET /employees called to fetch all employees");
        List<EmployeeResponseDTO> employeeDto = employeeService.getEmployees();
        log.info("Retrieved {} employees", employeeDto.size());
        return ResponseEntity.ok(employeeDto);
    }

    @Operation(
            summary = "Get employee by ID",
            description = "Retrieves an employee using the provided ID",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee found successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(@PathVariable Long id) {
        log.info("GET /employees/{} called to fetch employee by ID", id);
        EmployeeResponseDTO employeeDto = employeeService.getEmployeeById(id);
        log.info("Employee retrieved: id = {}", id);
        return ResponseEntity.ok(employeeDto);
    }

    @Operation(
            summary = "Get employees by name",
            description = "Finds employees whose name contains the provided value",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employees found successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeResponseDTO.class)))),
            @ApiResponse(responseCode = "404", description = "No employee found with the provided name", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/name/{name}")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByName(@PathVariable String name) {
        log.info("GET /employees/name/{} called to fetch employees by name", name);
        List<EmployeeResponseDTO> employeeDTO = employeeService.getEmployeeByName(name);
        log.info("Number of employees found with name '{}': {}", name, employeeDTO.size());
        return ResponseEntity.ok(employeeDTO);
    }

    @Operation(
            summary = "Replace employee data",
            description = "Replaces name, phone, and address of an employee",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully updated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(@PathVariable Long id, @RequestBody @Valid EmployeeUpdateRequestDTO dto) {
        log.info("PUT /employees/{} called to update employee with data: {}", id, dto);
        EmployeeResponseDTO employeeUpdated = employeeService.updateEmployeeById(id, dto);
        log.info("Employee updated successfully: id = {}", id);
        return ResponseEntity.ok(employeeUpdated);
    }

    @Operation(
            summary = "Reactivate employee",
            description = "Sets the contract's start date for an employee and reactivates them",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully reactivated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid reactivation date or employee is already active", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PatchMapping("/{id}/reactive")
    public ResponseEntity<EmployeeResponseDTO> reactiveEmployee(@PathVariable Long id, @RequestBody @Valid EmployeReactivateDTO dto) {
        log.info("PATCH /employees/{}/reactive called to reactivate employee with data: {}", id, dto);
        EmployeeResponseDTO employeeReactivated = employeeService.reactivateEmployeeId(id, dto);
        log.info("Employee reactivated successfully: id = {}", id);
        return ResponseEntity.ok(employeeReactivated);
    }

    @Operation(
            summary = "Inactivate employee",
            description = "Sets the contract termination date for an employee",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully inactivated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid termination date", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PatchMapping("/{id}/inactive")
    public ResponseEntity<EmployeeResponseDTO> inactiveEmployee(@PathVariable Long id, @RequestBody @Valid EmployeInactivateDTO dto) {
        log.info("PATCH /employees/{}/inactive called to inactivate employee with data: {}", id, dto);
        EmployeeResponseDTO employeeInactivated = employeeService.inactiveEmployeeId(id, dto);
        log.info("Employee inactivated successfully: id = {}", id);
        return ResponseEntity.ok(employeeInactivated);
    }

    @Operation(
            summary = "Delete employee",
            description = "Permanently deletes an employee by ID",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee successfully deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Cannot delete employee due to related records", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        log.info("DELETE /employees/{} called to delete employee", id);
        employeeService.deleteEmployeeId(id);
        log.info("Employee deleted successfully: id = {}", id);
        return ResponseEntity.noContent().build();
    }
}