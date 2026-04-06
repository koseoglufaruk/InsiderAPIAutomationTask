package com.petstore.dataproviders;

import com.petstore.enums.PetStatus;
import org.testng.annotations.DataProvider;

public class PetDataProvider {

    @DataProvider(name = "validPetStatuses")
    public static Object[][] validPetStatuses() {
        return new Object[][]{
                {PetStatus.AVAILABLE.getValue()},
                {PetStatus.PENDING.getValue()},
                {PetStatus.SOLD.getValue()}
        };
    }

    @DataProvider(name = "invalidPetIds")
    public static Object[][] invalidPetIds() {
        return new Object[][]{
                {0L, "Zero ID"},
                {-1L, "Negative ID"},
                {Long.MAX_VALUE, "Max Long ID"},
                {999999999999L, "Non-existent large ID"}
        };
    }

    @DataProvider(name = "invalidPetIdFormats")
    public static Object[][] invalidPetIdFormats() {
        return new Object[][]{
                {"abc", "Alphabetic string"},
                {"!@#$%", "Special characters"},
                {"12.34", "Decimal number"},
                {" ", "Whitespace"}
        };
    }

    @DataProvider(name = "invalidStatuses")
    public static Object[][] invalidStatuses() {
        return new Object[][]{
                {"invalid_status", "Non-existent status"},
                {"AVAILABLE", "Uppercase status"},
                {"", "Empty string status"},
                {"123", "Numeric status"},
                {"null", "Literal null string"}
        };
    }
}
