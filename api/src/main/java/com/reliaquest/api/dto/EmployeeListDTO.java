package com.reliaquest.api.dto;

import com.reliaquest.server.model.MockEmployee;
import lombok.Data;

import java.util.List;

@Data
public class EmployeeListDTO {

    private List<MockEmployee> data;
    private String status;
}
