package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.PipelineService;

// Controller: Handles pipeline/materialization module.

public class PipelineController {
    private final PipelineService service;
    private static final String[] PROJ_FIELDS = {"empid", "name", "department", "salary", "city"};

    public PipelineController(PipelineService service) {
        this.service = service;
    }

    public QueryResult runPipelined(String dept, double minSalary) {
        return service.runPipelined(dept, minSalary, PROJ_FIELDS);
    }

    public QueryResult runMaterialized(String dept, double minSalary) {
        return service.runMaterialized(dept, minSalary, PROJ_FIELDS);
    }
}
