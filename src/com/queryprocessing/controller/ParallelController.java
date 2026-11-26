package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.ParallelProcessingService;

// Controller: Handles parallel processing module.

public class ParallelController {
    private final ParallelProcessingService service;

    public ParallelController(ParallelProcessingService service) {
        this.service = service;
    }

    public QueryResult runRoundRobin(int workers, String filterField, double filterValue) throws Exception {
        return service.runRoundRobin(workers, filterField, filterValue);
    }

    public QueryResult runRange(int workers, String partField, String filterField, double filterValue) throws Exception {
        return service.runRangePartition(workers, partField, filterField, filterValue);
    }

    public QueryResult runHash(int workers, String partField, String filterField, double filterValue) throws Exception {
        return service.runHashPartition(workers, partField, filterField, filterValue);
    }

    public QueryResult runSequential(String filterField, double filterValue) {
        return service.runSequential(filterField, filterValue);
    }
}
