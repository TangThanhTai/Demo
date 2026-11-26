package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.SelectionService;

// Controller: Handles selection module interactions.

public class SelectionController {
    private final SelectionService service;

    public SelectionController(SelectionService service) {
        this.service = service;
    }

    public QueryResult runLinearSearch(String field, String operator, String value) {
        return service.runLinearSearch(field, operator, value);
    }

    public QueryResult runBinarySearch(String field, String value) {
        return service.runBinarySearch(field, value);
    }

    public QueryResult runPrimaryIndex(int id) {
        return service.runPrimaryIndexSearch(id);
    }

    public QueryResult runClusteringIndex(String field, String value) {
        return service.runClusteringIndexSearch(field, value);
    }

    public QueryResult runBPlusTree(String field, String value) {
        return service.runBPlusTreeSearch(field, value);
    }

    public QueryResult runBitmapIndex(String field, String value) {
        return service.runBitmapIndexSearch(field, value);
    }

    public QueryResult runConjunctive(String f1, String v1, String f2, String v2) {
        return service.runConjunctiveSearch(f1, v1, f2, v2);
    }

    public QueryResult runDisjunctive(String f1, String v1, String f2, String v2) {
        return service.runDisjunctiveSearch(f1, v1, f2, v2);
    }
}
