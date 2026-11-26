package com.queryprocessing.controller;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.service.JoinService;

// Controller: Handles join module interactions.
public class JoinController {
    private final JoinService service;

    public JoinController(JoinService service) {
        this.service = service;
    }

    public QueryResult runNestedLoop(String joinType) {
        return service.runNestedLoopJoin(joinType);
    }

    public QueryResult runIndexBasedNL() {
        return service.runIndexBasedNLJoin();
    }

    public QueryResult runSortMerge() {
        return service.runSortMergeJoin();
    }

    public QueryResult runHashJoin() {
        return service.runHashJoin();
    }

    public QueryResult runHybridHash() {
        return service.runHybridHashJoin();
    }
}
