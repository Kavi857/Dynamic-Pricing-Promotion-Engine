package com.promotionengine.promotion.dto;

public class ConditionDto {
    private Long id;
    private String field;
    private String operator;
    private String value;

    public ConditionDto() {}
    public ConditionDto(String field, String operator, String value) {
        this.field = field;
        this.operator = operator;
        this.value = value;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
