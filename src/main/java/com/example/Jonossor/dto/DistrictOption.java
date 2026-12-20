package com.example.Jonossor.dto;

public class DistrictOption {
    private String value;
    private String bn;
    private String en;

    public DistrictOption() { }

    public DistrictOption(String value, String bn, String en) {
        this.value = value;
        this.bn = bn;
        this.en = en;
    }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getBn() { return bn; }
    public void setBn(String bn) { this.bn = bn; }
    public String getEn() { return en; }
    public void setEn(String en) { this.en = en; }
}
