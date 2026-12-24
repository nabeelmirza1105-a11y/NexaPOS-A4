package com.example.nexapos;

/** One line of any report. */
public class ReportRow {
    final String number, name, detail;
    final double amount;

    ReportRow(String number, String name, String detail, double amount) {
        this.number = number;
        this.name = name;
        this.detail = detail;
        this.amount = amount;
    }
}
