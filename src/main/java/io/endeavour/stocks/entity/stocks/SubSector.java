package io.endeavour.stocks.entity.stocks;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "subsector_lookup", schema = "endeavour")
public class SubSector {
    @Id
    @Column(name = "subsector_id")
    private Integer subSectorId;

    @Column(name = "subsector_name")
    private String subSectorName;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "sector_id")
    private Sector sectorObj;

    public Integer getSubSectorId() {
        return subSectorId;
    }

    public void setSubSectorId(Integer subSectorId) {
        this.subSectorId = subSectorId;
    }

    public String getSubSectorName() {
        return subSectorName;
    }

    public void setSubSectorName(String subSectorName) {
        this.subSectorName = subSectorName;
    }

    public Sector getSectorObj() {
        return sectorObj;
    }

    public void setSectorObj(Sector sectorObj) {
        this.sectorObj = sectorObj;
    }

    @Override
    public String toString() {
        return "SubSector{" +
                "subSectorId=" + subSectorId +
                ", subSectorName='" + subSectorName + '\'' +
                ", sectorObj=" + sectorObj +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SubSector subSector = (SubSector) o;
        return Objects.equals(subSectorId, subSector.subSectorId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(subSectorId);
    }
}
