package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.AggregateService;

// Controller: Handles aggregate module interactions.

public class AggregateController {
    private final AggregateService service;

    public AggregateController(AggregateService service) {
        this.service = service;
    }

    public QueryResult runTableScan(String field, String[] functions) {
        return service.runTableScanAggregate(field, functions);
    }

    public QueryResult runSortGrouping(String groupBy, String field, String[] functions) {
        return service.runSortBasedGrouping(groupBy, field, functions);
    }

    public QueryResult runHashGrouping(String groupBy, String field, String[] functions) {
        return service.runHashBasedGrouping(groupBy, field, functions);
    }
}
