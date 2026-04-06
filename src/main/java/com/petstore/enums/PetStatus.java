package com.petstore.enums;

import lombok.Getter;

@Getter
public enum PetStatus {

    AVAILABLE("available"),
    PENDING("pending"),
    SOLD("sold");

    private final String value;

    PetStatus(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
