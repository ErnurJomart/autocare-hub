package com.autocare.autocare_hub.model;

public enum ServiceCategory {
    STO("На СТО"),
    MOBILE("Выезд на место"),
    CONSUMABLES("Расходники");

    private final String label;

    ServiceCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}