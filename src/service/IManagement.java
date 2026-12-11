package service;

import java.util.List;
import model.Designer;

public interface IManagement {
    void createNewList(List<Designer> newDesigners);

    boolean addDesigner(Designer designer);

    boolean removeDesignerById(String designerId);

    void printAllDesigners();

    Designer findById(String designerId);

    List<Designer> searchByName(String keyword);

    void sortByIncomeDescending();

    List<Designer> getAllDesigners();

    boolean saveToTextFile(String filePath);

    boolean loadFromTextFile(String filePath);

    boolean saveToBinaryFile(String filePath);

    boolean loadFromBinaryFile(String filePath);

    boolean updateDesigner(String designerId, Designer updatedDesigner);

    boolean exportToCSV(String filePath, List<Designer> list);
}