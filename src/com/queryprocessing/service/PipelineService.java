package com.queryprocessing.service;

import com.queryprocessing.algorithm.iterator.IteratorModel;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryResult;
import java.util.List;
import java.util.function.Predicate;

// Service: Coordinates pipeline and materialization demonstrations.
public class PipelineService {
    private final EmployeeDAO employeeDAO;
    private final IteratorModel iteratorModel;

    public PipelineService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
        this.iteratorModel = new IteratorModel();
    }

    public QueryResult runPipelined(String dept, double minSalary, String[] projFields) {
        List<Employee> data = employeeDAO.findAll();

        // Build operator tree: Scan → Select(dept) → Select(salary) → Project
        IteratorModel.ScanOperator scan = new IteratorModel.ScanOperator(data);
        IteratorModel.SelectionOperator sel1 = new IteratorModel.SelectionOperator(scan,
                e -> e.getDepartment().equalsIgnoreCase(dept),
                "department='" + dept + "'");
        IteratorModel.SelectionOperator sel2 = new IteratorModel.SelectionOperator(sel1,
                e -> e.getSalary() >= minSalary,
                "salary>=" + minSalary);
        IteratorModel.ProjectionOperator proj = new IteratorModel.ProjectionOperator(sel2, projFields);

        return iteratorModel.runPipeline(proj, "PIPELINED");
    }

    public QueryResult runMaterialized(String dept, double minSalary, String[] projFields) {
        List<Employee> data = employeeDAO.findAll();
        Predicate<Employee> condition = e ->
                e.getDepartment().equalsIgnoreCase(dept) && e.getSalary() >= minSalary;
        return iteratorModel.runMaterialized(data, condition,
                "department='" + dept + "' AND salary>=" + minSalary, projFields);
    }
}
