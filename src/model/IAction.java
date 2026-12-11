package model;

public interface IAction {
    void displayInfo();

    double calculateIncome() throws Exception;

    String toFileString();

    String draw();

    String useDesignTool();

}