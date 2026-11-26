package com.queryprocessing.util;

import java.util.List;
import javax.swing.table.AbstractTableModel;

// Utility: Creates Swing TableModel from dynamic column/row data.

public class TableModelUtil extends AbstractTableModel {
    private String[] columnNames;
    private List<Object[]> data;

    public TableModelUtil(String[] columnNames, List<Object[]> data) {
        this.columnNames = columnNames;
        this.data = data;
    }

    @Override
    public int getRowCount() { return data.size(); }

    @Override
    public int getColumnCount() { return columnNames.length; }

    @Override
    public String getColumnName(int col) { return columnNames[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        if (row < data.size() && col < columnNames.length) {
            Object[] rowData = data.get(row);
            if (col < rowData.length) return rowData[col];
        }
        return "";
    }

    @Override
    public boolean isCellEditable(int row, int col) { return false; }

    public void setData(String[] columnNames, List<Object[]> data) {
        this.columnNames = columnNames;
        this.data = data;
        fireTableStructureChanged();
    }

    public void refresh(List<Object[]> newData) {
        this.data = newData;
        fireTableDataChanged();
    }
}
