package com.autocare.autocare_hub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VehicleRequest {

    @NotBlank(message = "Укажите марку авто (например, Toyota)")
    private String brand;

    @NotBlank(message = "Укажите модель (например, Camry)")
    private String model;

    @NotNull(message = "Укажите год выпуска")
    @Min(value = 1970, message = "Год должен быть не раньше 1970")
    @Max(value = 2027, message = "Укажите корректный год выпуска")
    private Integer manufactureYear;

    @NotBlank(message = "Укажите госномер (например, 777AAA01)")
    private String plateNumber;

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
}