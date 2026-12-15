package com.hrpayroll.hrpayrollsystem.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AttendanceStatusConverter
        implements AttributeConverter<AttendanceStatus, String> {

    @Override
    public String convertToDatabaseColumn(AttendanceStatus status) {

        if (status == null) {
            return null;
        }

        switch (status) {
            case Present:
                return "Present";
            case Absent:
                return "Absent";
            case Half_Day:
                return "Half-Day";
            case Work_From_Home:
                return "Work From Home";
            default:
                throw new IllegalArgumentException("Invalid attendance status");
        }
    }

    @Override
    public AttendanceStatus convertToEntityAttribute(String value) {

        if (value == null) {
            return null;
        }

        switch (value) {
            case "Present":
                return AttendanceStatus.Present;
            case "Absent":
                return AttendanceStatus.Absent;
            case "Half-Day":
                return AttendanceStatus.Half_Day;
            case "Work From Home":
                return AttendanceStatus.Work_From_Home;
            default:
                throw new IllegalArgumentException("Unknown attendance status: " + value);
        }
    }
}