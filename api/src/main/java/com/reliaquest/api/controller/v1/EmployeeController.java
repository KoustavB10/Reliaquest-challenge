package com.reliaquest.api.controller.v1;

import com.reliaquest.api.aspect.Log;
import com.reliaquest.api.constant.ACTION;
import com.reliaquest.api.controller.IEmployeeController;
import com.reliaquest.api.service.v1.EmployeeService;
import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/employee")
@Slf4j
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<MockEmployee, CreateMockEmployeeInput> {

    private final EmployeeService employeeService;

    @Override
    @Log(message = "EmployeeController:getAllEmployees")
    public ResponseEntity<List<MockEmployee>> getAllEmployees() {
        List<MockEmployee> employees = employeeService.getAllEmployeesOrByName(ACTION.GET_ALL_EMPLOYEES, null);
        return ResponseEntity.ok()
                .header("total-count", String.valueOf(employees.size()))
                .body(employees);
    }

    @Override
    @Log(message = "EmployeeController:getEmployeesByNameSearch")
    public ResponseEntity<List<MockEmployee>> getEmployeesByNameSearch(String searchString) {
        List<MockEmployee> employeesByName =
                employeeService.getAllEmployeesOrByName(ACTION.SEARCH_EMPLOYEES_BY_NAME, searchString);
        return ResponseEntity.ok()
                .header("total-count", String.valueOf(employeesByName.size()))
                .body(employeesByName);
    }

    @Override
    @Log(message = "EmployeeController:getEmployeeById")
    public ResponseEntity<MockEmployee> getEmployeeById(String id) {
        Optional<MockEmployee> employeeResponse = employeeService.getEmployeeById(id);
        return employeeResponse
                .map(employee -> ResponseEntity.ok().body(employee))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    @Log(message = "EmployeeController:getHighestSalaryOfEmployees")
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        return ResponseEntity.ok().body(employeeService.getHighestSalaryOfEmployees());
    }

    @Override
    @Log(message = "EmployeeController:getTopTenHighestEarningEmployeeNames")
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        return ResponseEntity.ok().body(employeeService.getTop10HighestEarningEmployeeNames());
    }

    @Override
    @Log(message = "EmployeeController:createEmployee")
    public ResponseEntity<MockEmployee> createEmployee(CreateMockEmployeeInput employeeInput) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(employeeInput));
    }

    @Override
    @Log(message = "EmployeeController:deleteEmployeeById")
    public ResponseEntity<String> deleteEmployeeById(String id) {
        Optional<String> deletedEmployee = employeeService.deleteEmployeeById(id);
        return deletedEmployee
                .map(employee -> ResponseEntity.status(HttpStatus.NO_CONTENT).body(employee))
                .orElse(ResponseEntity.notFound().build());
    }
}
