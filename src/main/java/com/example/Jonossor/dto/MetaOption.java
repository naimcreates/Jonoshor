package com.example.Jonossor.dto;

public class MetaOption {
    private String value;
    private String label;

    public MetaOption() { }
    public MetaOption(String value, String label) { this.value = value; this.label = label; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
