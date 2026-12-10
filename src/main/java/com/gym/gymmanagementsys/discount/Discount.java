package com.gym.gymmanagementsys.discount;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

@Entity
public class Discount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String type;                       // HOLIDAY, ANNIVERSARY
    @Column(precision = 5, scale = 2)
    private BigDecimal percent;
    private boolean active = true;

    // yearly window (repeats every year)
    private Integer startMonth, startDay, endMonth, endDay;

    public boolean isApplicable(LocalDate date) {
        if (!active) return false;
        if (startMonth == null) return true;
        LocalDate start = LocalDate.of(date.getYear(), startMonth, startDay);
        LocalDate end = LocalDate.of(date.getYear(), endMonth, endDay);
        return !date.isBefore(start) && !date.isAfter(end);
    }

    public String getWindowLabel() {
        if (startMonth == null) return "Always";
        String from = Month.of(startMonth).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + startDay;
        String to = Month.of(endMonth).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + endDay;
        return from.equals(to) ? from : from + " - " + to;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getPercent() { return percent; }
    public void setPercent(BigDecimal percent) { this.percent = percent; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Integer getStartMonth() { return startMonth; }
    public void setStartMonth(Integer startMonth) { this.startMonth = startMonth; }
    public Integer getStartDay() { return startDay; }
    public void setStartDay(Integer startDay) { this.startDay = startDay; }
    public Integer getEndMonth() { return endMonth; }
    public void setEndMonth(Integer endMonth) { this.endMonth = endMonth; }
    public Integer getEndDay() { return endDay; }
    public void setEndDay(Integer endDay) { this.endDay = endDay; }
}