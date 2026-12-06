package org.example.entities;

public class Device {
    private int id;
    private int clientId;
    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;

    public Device() {
    }

    public Device(int id, int clientId, String deviceType, String brand, String model, String serialNumber) {
        this.id = id;
        this.clientId = clientId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
    }

    public Device(int clientId, String deviceType, String brand, String model, String serialNumber) {
        this.clientId = clientId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    @Override
    public String toString() {
        return String.format("Device [ID=%d, КлиентID=%d, Тип='%s', Бренд='%s', Модель='%s', Серийный №='%s']",
                id, clientId, deviceType, brand, model, serialNumber);
    }
}
