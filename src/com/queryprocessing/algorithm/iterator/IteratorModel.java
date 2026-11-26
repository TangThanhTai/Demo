package com.queryprocessing.algorithm.iterator;

import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;


// Algorithm: Iterator (Volcano/Pipeline) Model - Chapter 18.
// Each operator implements open/getNext/close interface.
// Demonstrates pipelining vs materialization.

public class IteratorModel {

    // /Abstract iterator operator.

    public static abstract class Operator {
        protected Operator child;
        protected List<QueryStep> steps = new ArrayList<>();
        protected String name;

        public abstract void open();
        public abstract Employee getNext();
        public abstract void close();
        public List<QueryStep> getSteps() { return steps; }

        // Dùng chung một danh sách trace cho cả cây operator để thấy đúng thứ tự xen kẽ của pipelining. 
        public void shareTrace(List<QueryStep> shared) {
            this.steps = shared;
            if (child != null) child.shareTrace(shared);
        }
        public String getName() { return name; }
    }

    // Scan operator: reads from a list (simulates disk scan).

    public static class ScanOperator extends Operator {
        private List<Employee> data;
        private int cursor;

        public ScanOperator(List<Employee> data) {
            this.data = data;
            this.name = "Scan";
        }

        @Override
        public void open() {
            cursor = 0;
            steps.add(new QueryStep(steps.size() + 1, "OPEN", "ScanOperator.open() - ready to scan " + data.size() + " records"));
        }

        @Override
        public Employee getNext() {
            if (cursor < data.size()) {
                Employee e = data.get(cursor++);
                steps.add(new QueryStep(steps.size() + 1, "GET_NEXT", "Scan yields: " + e.getName() + " (id=" + e.getEmpId() + ")"));
                return e;
            }
            return null;
        }

        @Override
        public void close() {
            steps.add(new QueryStep(steps.size() + 1, "CLOSE", "ScanOperator.close() - scanned " + cursor + " records"));
        }
    }

    // Selection operator: filters records by predicate.

    public static class SelectionOperator extends Operator {
        private Predicate<Employee> predicate;
        private String condition;

        public SelectionOperator(Operator child, Predicate<Employee> predicate, String condition) {
            this.child = child;
            this.predicate = predicate;
            this.condition = condition;
            this.name = "Selection[" + condition + "]";
        }

        @Override
        public void open() {
            child.open();
            steps.add(new QueryStep(steps.size() + 1, "OPEN", "SelectionOperator.open() - condition: " + condition));
        }

        @Override
        public Employee getNext() {
            Employee e;
            while ((e = child.getNext()) != null) {
                if (predicate.test(e)) {
                    steps.add(new QueryStep(steps.size() + 1, "GET_NEXT", "Selection PASS: " + e.getName()));
                    return e;
                } else {
                    steps.add(new QueryStep(steps.size() + 1, "FILTER", "Selection REJECT: " + e.getName()));
                }
            }
            return null;
        }

        @Override
        public void close() {
            child.close();
            steps.add(new QueryStep(steps.size() + 1, "CLOSE", "SelectionOperator.close()"));
        }
    }

    // Projection operator: extracts specified fields.

    public static class ProjectionOperator extends Operator {
        private String[] fields;

        public ProjectionOperator(Operator child, String[] fields) {
            this.child = child;
            this.fields = fields;
            this.name = "Projection" + java.util.Arrays.toString(fields);
        }

        @Override
        public void open() {
            child.open();
            steps.add(new QueryStep(steps.size() + 1, "OPEN", "ProjectionOperator.open() - fields: " + java.util.Arrays.toString(fields)));
        }

        @Override
        public Employee getNext() {
            Employee e = child.getNext();
            if (e != null) {
                steps.add(new QueryStep(steps.size() + 1, "GET_NEXT", "Project: " + e.getName() +
                        " → [" + String.join(", ", fields) + "]"));
            }
            return e; // truyền nguyên bản ghi; cột được chiếu khi ghi ra kết quả (runPipeline)
        }

        @Override
        public void close() {
            child.close();
            steps.add(new QueryStep(steps.size() + 1, "CLOSE", "ProjectionOperator.close()"));
        }
    }

    // Pipeline với 5 cột mặc định (không chiếu cột). 
    public QueryResult runPipeline(Operator root, String mode) {
        return runPipeline(root, mode, null);
    }

    
    // Runs a pipeline of operators, collecting all steps in chronological order.
    // If projFields != null, the output contains only those columns.
    
    public QueryResult runPipeline(Operator root, String mode, String[] projFields) {
        QueryResult result = new QueryResult(columnsFor(projFields));

        List<QueryStep> trace = new ArrayList<>();
        trace.add(new QueryStep(1, "MODE", "Evaluation mode: " + mode));
        root.shareTrace(trace);

        root.open();
        Employee e;
        while ((e = root.getNext()) != null) {
            result.addRow(rowFor(e, projFields));
        }
        root.close();

        trace.add(new QueryStep(trace.size() + 1, "RESULT",
                "Pipelined: " + result.getRowCount() + " records returned, only 1 record in flight at a time."));
        for (QueryStep s : trace) result.addStep(s);
        return result;
    }

    // Materialized evaluation: each operator fully processes and stores intermediate results.
    public QueryResult runMaterialized(List<Employee> data, Predicate<Employee> condition,
                                        String conditionStr, String[] projFields) {
        QueryResult result = new QueryResult(columnsFor(projFields));
        List<QueryStep> steps = new ArrayList<>();
        int stepNum = 1;

        // Step 1: Scan ALL
        steps.add(new QueryStep(stepNum++, "MATERIALIZE-SCAN",
                "Scanning all " + data.size() + " records → store in temp table T1"));
        List<Employee> t1 = new ArrayList<>(data);

        // Step 2: Apply selection → materialize T2
        steps.add(new QueryStep(stepNum++, "MATERIALIZE-SELECT",
                "Applying selection σ[" + conditionStr + "] on T1 → store in temp table T2"));
        List<Employee> t2 = new ArrayList<>();
        for (Employee e : t1) {
            if (condition.test(e)) t2.add(e);
        }
        steps.add(new QueryStep(stepNum++, "T2",
                "Intermediate result T2: " + t2.size() + " records (materialized to memory)"));

        // Step 3: Apply projection → materialize T3
        steps.add(new QueryStep(stepNum++, "MATERIALIZE-PROJECT",
                "Applying projection π[" + java.util.Arrays.toString(projFields) + "] on T2 → T3"));
        for (Employee e : t2) {
            result.addRow(rowFor(e, projFields));
        }
        steps.add(new QueryStep(stepNum++, "T3-FINAL",
                "Final result T3: " + result.getRowCount() + " records"));

        steps.add(new QueryStep(stepNum, "ANALYSIS",
                "Materialized: intermediate results stored between each operator.\n" +
                "Memory needed: T1(" + t1.size() + ") + T2(" + t2.size() + ") + output(" + result.getRowCount() + ")\n" +
                "Compare with Pipelining: only 1 record in memory at a time."));

        for (QueryStep s : steps) result.addStep(s);
        return result;
    }

    private static final String[] DEFAULT_COLS = {"EmpID", "Name", "Department", "Salary", "City"};

    private String[] columnsFor(String[] projFields) {
        return (projFields == null || projFields.length == 0) ? DEFAULT_COLS : projFields;
    }

    private Object[] rowFor(Employee e, String[] projFields) {
        if (projFields == null || projFields.length == 0) {
            return new Object[]{e.getEmpId(), e.getName(), e.getDepartment(),
                    String.format("%.0f", e.getSalary()), e.getCity()};
        }
        Object[] row = new Object[projFields.length];
        for (int i = 0; i < projFields.length; i++) {
            Object v = e.getField(projFields[i].toLowerCase());
            row[i] = v == null ? "" : v;
        }
        return row;
    }
}