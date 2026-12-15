package cinema.model;

import java.io.Serializable;

public class Hall implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private int rows;
    private int cols;

    public Hall(int id, String name, int rows, int cols) {
        this.id = id;
        this.name = name;
        this.rows = rows;
        this.cols = cols;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }

    @Override
    public String toString() {
        return "Hall " + id + ": " + name + " | " + rows + " x " + cols;
    }
}
