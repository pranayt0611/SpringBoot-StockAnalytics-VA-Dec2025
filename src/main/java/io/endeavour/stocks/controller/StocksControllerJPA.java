package io.endeavour.stocks.controller;

import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.entity.stocks.SubSector;
import io.endeavour.stocks.service.SectorJpaService;
import io.endeavour.stocks.service.SubSectorJpaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/stocksJpa")
public class StocksControllerJPA {
    @Autowired
    SectorJpaService sectorJpaService;

    @Autowired
    SubSectorJpaService subSectorJpaService;

    @GetMapping("/getAllSectors")
    public List<Sector> getAllSectors() {
        return sectorJpaService.getAllSectors();
    }

    @GetMapping("/getAllSubSectors")
    public List<SubSector> getAllSubSectors() {
        return subSectorJpaService.getAllSubSectors();
    }


}
