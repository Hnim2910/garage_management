package com.garage.model;

public class WarehouseStaff {
    private String staffId;
    private String fullName;
    private String warehouseLocation;
    private String shiftSchedule;

    public WarehouseStaff() {
    }

    public WarehouseStaff(String staffId, String fullName, String warehouseLocation, String shiftSchedule) {
        this.staffId = staffId;
        this.fullName = fullName;
        this.warehouseLocation = warehouseLocation;
        this.shiftSchedule = shiftSchedule;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getWarehouseLocation() {
        return warehouseLocation;
    }

    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    public String getShiftSchedule() {
        return shiftSchedule;
    }

    public void setShiftSchedule(String shiftSchedule) {
        this.shiftSchedule = shiftSchedule;
    }

    @Override
    public String toString() {
        return "WarehouseStaff{" +
                "staffId='" + staffId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", warehouseLocation='" + warehouseLocation + '\'' +
                ", shiftSchedule='" + shiftSchedule + '\'' +
                '}';
    }
}
