package com.gym.gymmanagementsys.branch;

import jakarta.persistence.*;

@Entity
public class Branch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String branchName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "location_id")
    private Location location;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
}