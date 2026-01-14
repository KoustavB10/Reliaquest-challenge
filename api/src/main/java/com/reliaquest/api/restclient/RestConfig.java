package com.reliaquest.api.restclient;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "server.resource")
@Data
public class RestConfig {

    private String host = "http://127.0.0.1:8112";

    private String getAllEmployeesEndpoint = "/api/v1/employee";

    private String createEmployeeEndpoint = "/api/v1/employee";

    private String deleteEmployeeEndpoint = "/api/v1/employee";

    public String getAllEmployeesEndpoint() {
        return host.concat(getAllEmployeesEndpoint);
    }

    public String getCreateEmployeeEndpoint() {
        return host.concat(createEmployeeEndpoint);
    }

    public String getDeleteEmployeeEndpoint() {
        return host.concat(deleteEmployeeEndpoint);
    }
}
