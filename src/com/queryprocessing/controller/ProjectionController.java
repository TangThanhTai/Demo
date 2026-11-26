package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.ProjectionService;

// Controller: Handles projection and set operations.
public class ProjectionController {
    private final ProjectionService service;

    public ProjectionController(ProjectionService service) {
        this.service = service;
    }

    public QueryResult runProject(String[] fields) { return service.runProject(fields); }
    public QueryResult runDedupBySort(String[] fields) { return service.runEliminateDuplicatesBySort(fields); }
    public QueryResult runDedupByHash(String[] fields) { return service.runEliminateDuplicatesByHash(fields); }
    public QueryResult runUnion(String[] fields) { return service.runUnion(fields); }
    public QueryResult runUnionAll(String[] fields) { return service.runUnionAll(fields); }
    public QueryResult runIntersect(String[] fields) { return service.runIntersect(fields); }
    public QueryResult runSetDifference(String[] fields) { return service.runSetDifference(fields); }
    public QueryResult runCartesianProduct() { return service.runCartesianProduct(); }
}
