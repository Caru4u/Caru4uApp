package com.Caru4u.Customer_Registration.Model;

public class AddressRequest {

    private Long apartmentOrVillaId;
    private String blockOrCrossName;
    private String plotNumber;

    public Long getApartmentOrVillaId() {
        return apartmentOrVillaId;
    }

    public void setApartmentOrVillaId(Long apartmentOrVillaId) {
        this.apartmentOrVillaId = apartmentOrVillaId;
    }

    public String getBlockOrCrossName() {
        return blockOrCrossName;
    }

    public void setBlockOrCrossName(String blockOrCrossName) {
        this.blockOrCrossName = blockOrCrossName;
    }

    public String getPlotNumber() {
        return plotNumber;
    }

    public void setPlotNumber(String plotNumber) {
        this.plotNumber = plotNumber;
    }
}