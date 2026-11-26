package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.SortingService;

// Controller: Handles sorting module interactions.

public class SortingController {
    private final SortingService service;

    public SortingController(SortingService service) {
        this.service = service;
    }

    public QueryResult runExternalSort(String field, int bufferBlocks, int blockSize) {
        return service.runExternalSort(field, bufferBlocks, blockSize);
    }
}
