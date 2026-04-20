package com.example.icleanwhere.data;

import com.example.icleanwhere.model.Personnel;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PersonnelStorage {
    private static final File FILE = new File(System.getProperty("user.home"), ".icleanwhere/personnel.json");
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        FILE.getParentFile().mkdirs();
    }

    public static ObservableList<Personnel> loadPersonnel() {
        if (!FILE.exists()) {
            List<Personnel> defaultList = createDefaultList();
            savePersonnel(defaultList);
            return FXCollections.observableArrayList(defaultList);
        }
        try {
            List<Personnel> list = mapper.readValue(FILE, mapper.getTypeFactory().constructCollectionType(List.class, Personnel.class));
            return FXCollections.observableArrayList(list);
        } catch (IOException e) {
            e.printStackTrace();
            return FXCollections.observableArrayList(createDefaultList());
        }
    }

    public static void savePersonnel(List<Personnel> personnelList) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(FILE, personnelList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static List<Personnel> createDefaultList() {
        return new ArrayList<>(Arrays.asList(
                new Personnel("Maria Santos", "PTC", "7:30 AM - 6:00 PM", "1010",
                        "Usually at PTC, responsible for main building lobby and entrance areas.", "Available"),
                new Personnel("Pedro Reyes", "CSDL/ITS", "7:30 AM - 6:00 PM", "4030",
                        "Usually at CSDL/ITS, specialized in laboratory cleaning and chemical spill response.", "Busy"),
                new Personnel("Linda Ramos", "GYM", "7:30 AM - 6:00 PM", "5040",
                        "Usually at GYM, handles gymnasium and sports facility cleaning.", "Available"),
                new Personnel("Rosa Garcia", "RS", "7:30 AM - 6:00 PM", "3020",
                        "Usually at RS, covers library areas including reading rooms and study halls.", "Available"),
                new Personnel("Carlos Mendoza", "BS", "7:30 AM - 6:00 PM", "6010",
                        "Usually at BS, maintains student lounges and common areas.", "Available"),
                new Personnel("Ana Lopez", "GYM", "7:30 AM - 6:00 PM", "5041",
                        "Usually at GYM, handles gymnasium and sports facility cleaning.", "Available"),
                new Personnel("Jose Rizal", "OP", "7:30 AM - 6:00 PM", "2020",
                        "Usually at OP, handles administrative offices and meeting rooms.", "Busy"),
                new Personnel("Clara Tan", "CHS", "7:30 AM - 6:00 PM", "7010",
                        "Usually at CHS, keeps cafeteria and dining areas clean.", "Available"),
                new Personnel("Yuri Sarzaba", "PTC", "7:30 AM - 6:00 PM", "1110",
                        "Usually at PTC, assists with events.", "Available"),
                new Personnel("Mickey Mouse", "GYM", "7:30 AM - 6:00 PM", "2220",
                        "Usually at GYM, equipment maintenance.", "Available"),
                new Personnel("Wriothesley", "PTC", "7:30 AM - 6:00 PM", "3330",
                        "Usually at PTC, security and cleaning.", "Busy"),
                new Personnel("Elena Cruz", "Forest", "7:30 AM - 6:00 PM", "4440",
                        "Usually at Forest, maintains forest trails and outdoor areas.", "Available"),
                new Personnel("Marco Polo", "SP", "7:30 AM - 6:00 PM", "5550",
                        "Usually at SP, sports complex cleaning.", "Busy"),
                new Personnel("Sofia Vergara", "MBA", "7:30 AM - 6:00 PM", "6660",
                        "Usually at MBA, business building maintenance.", "Available")
        ));
    }
}