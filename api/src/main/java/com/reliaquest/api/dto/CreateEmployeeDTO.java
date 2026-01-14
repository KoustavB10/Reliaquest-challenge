package com.reliaquest.api.dto;

import com.reliaquest.server.model.MockEmployee;
import lombok.Data;

@Data
public class CreateEmployeeDTO {

    private MockEmployee data;
    private String status;
}
