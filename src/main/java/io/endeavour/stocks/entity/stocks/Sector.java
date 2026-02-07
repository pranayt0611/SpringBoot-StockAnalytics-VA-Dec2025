package io.endeavour.stocks.entity.stocks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "sector_lookup", schema = "endeavour")
public class Sector {
    @Id
    @Column(name = "sector_id")
    private Integer sectorId;
    @Column(name = "sector_name")
    private String sectorName;

    @OneToMany(mappedBy = "sectorObj", fetch = FetchType.EAGER)
    private List<SubSector> subSectors;

    public Integer getSectorId() {
        return sectorId;
    }

    public void setSectorId(Integer sectorId) {
        this.sectorId = sectorId;
    }

    public String getSectorName() {
        return sectorName;
    }

    public void setSectorName(String sectorName) {
        this.sectorName = sectorName;
    }

    public List<SubSector> getSubSectors() {
        return subSectors;
    }

    public void setSubSectors(List<SubSector> subSectors) {
        this.subSectors = subSectors;
    }

    @Override
    public String toString() {
        return "Sector{" +
                "sectorId=" + sectorId +
                ", sectorName='" + sectorName + '\'' +
                ", subSectors=" + subSectors +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Sector sector = (Sector) o;
        return Objects.equals(sectorId, sector.sectorId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sectorId);
    }
}
