package com.reliaquest.api.service.v1;

import com.reliaquest.api.constant.ACTION;
import com.reliaquest.api.dto.CreateEmployeeDTO;
import com.reliaquest.api.dto.DeleteEmployeeDTO;
import com.reliaquest.api.dto.EmployeeListDTO;
import com.reliaquest.api.restclient.RestClient;
import com.reliaquest.api.restclient.RestConfig;
import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.DeleteMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;

import java.util.*;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeService {

    private List<MockEmployee> mockEmployees;
    private final RestClient restClient;
    private final RestConfig restConfig;

    @PostConstruct
    public void init() {
        getOrUpdateEmployeeList();
    }

    public List<MockEmployee> getAllEmployeesOrByName(ACTION actionType, String searchName) {

        if (ACTION.SEARCH_EMPLOYEES_BY_NAME.equals(actionType)) {
            return getEmployeesByName(searchName);
        }
        return mockEmployees;
    }

    private List<MockEmployee> getEmployeesByName(String searchName) {
        if (!StringUtils.hasText(searchName)) {
            throw new IllegalArgumentException("Search name cannot be empty");
        }
        return mockEmployees.stream()
                .filter(employee -> employee.getName().contains(searchName))
                .toList();
    }

    public Optional<MockEmployee> getEmployeeById(String id) {
        if (!StringUtils.hasText(id)) {
            throw new IllegalArgumentException("Invalid Employee ID");
        }
        return mockEmployees.stream()
                .filter(employee -> employee.getId().toString().equals(id))
                .findFirst();
    }

    public Integer getHighestSalaryOfEmployees() {
        return mockEmployees.stream()
                .map(MockEmployee::getSalary)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTop10HighestEarningEmployeeNames() {
        return mockEmployees.stream()
                .sorted(Comparator.comparingInt(MockEmployee::getSalary).reversed())
                .limit(10)
                .map(MockEmployee::getName)
                .toList();
    }

    public MockEmployee createEmployee(CreateMockEmployeeInput employee) {
        log.info("Creating employee");
        HttpEntity<CreateMockEmployeeInput> request = getHttpEntityRequest(employee, HttpMethod.POST);
        CreateEmployeeDTO createdEmployee = restClient.request
                (restConfig.getCreateEmployeeEndpoint(), HttpMethod.POST, request, CreateEmployeeDTO.class).getBody();
        if (Objects.isNull(createdEmployee)) {
            throw new RuntimeException("Employee creation failed");
        }
        log.info("New employee created");
        getOrUpdateEmployeeList();
        return createdEmployee.getData();
    }

    public Optional<String> deleteEmployeeById(String id) {
        log.info("Deleting employee with id {}", id);
        MockEmployee employeeToBeDeleted = mockEmployees.stream()
                .filter(employee -> employee.getId().toString().equals(id))
                .findFirst().orElse(null);
        if (Objects.isNull(employeeToBeDeleted)) {
            log.info("Invalid employee id {}", id);
            throw new IllegalArgumentException("Invalid employee");
        }
        DeleteMockEmployeeInput deleteMockEmployeeInput = new DeleteMockEmployeeInput();
        deleteMockEmployeeInput.setName(employeeToBeDeleted.getName());
        HttpEntity<DeleteMockEmployeeInput> request = getHttpEntityRequest(deleteMockEmployeeInput, HttpMethod.DELETE);
        DeleteEmployeeDTO deleteEmployee = restClient.request
                (restConfig.getDeleteEmployeeEndpoint(), HttpMethod.DELETE, request, DeleteEmployeeDTO.class).getBody();

        if(Objects.isNull(deleteEmployee)) {
            log.info("Error while deleting employee");
            throw new RuntimeException("Error while deleting employee");
        }
        if(Boolean.TRUE.equals(deleteEmployee.getData())) {
            log.info("Employee deleted with id {}", id);
            getOrUpdateEmployeeList();
            return Optional.of(id);
        }
        return Optional.empty();
    }

    private void getOrUpdateEmployeeList() {
        ResponseEntity<EmployeeListDTO> employeeListResponse = restClient.request
                (restConfig.getAllEmployeesEndpoint(), HttpMethod.GET, null, EmployeeListDTO.class);
        if(employeeListResponse.getStatusCode().is2xxSuccessful() && Objects.nonNull(employeeListResponse.getBody())) {
            log.info("Fetched employee list of {} employees", employeeListResponse.getBody().getData().size());
            this.mockEmployees = employeeListResponse.getBody().getData();
        }
    }

    private <REQ> HttpEntity<REQ> getHttpEntityRequest(REQ request, HttpMethod httpMethod) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(HttpMethod.DELETE.equals(httpMethod)) {
            return new HttpEntity<>(request);
        }
        return new HttpEntity<>(request, headers);
    }
}
