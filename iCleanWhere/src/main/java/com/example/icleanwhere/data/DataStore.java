package com.example.icleanwhere.data;

import com.example.icleanwhere.model.Personnel;
import javafx.collections.ObservableList;

public class DataStore {
    private static ObservableList<Personnel> personnelList = PersonnelStorage.loadPersonnel();

    public static ObservableList<Personnel> getPersonnelList() {
        return personnelList;
    }

    public static void addPersonnel(Personnel p) {
        personnelList.add(p);
        PersonnelStorage.savePersonnel(personnelList);
    }

    public static void updatePersonnel(Personnel updated) {
        // Find by name (could be improved with unique ID)
        for (int i = 0; i < personnelList.size(); i++) {
            if (personnelList.get(i).getName().equals(updated.getName())) {
                personnelList.set(i, updated);
                break;
            }
        }
        PersonnelStorage.savePersonnel(personnelList);
    }
}