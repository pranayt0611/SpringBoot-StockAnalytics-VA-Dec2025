package io.endeavour.stocks.service;

import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.repository.stocks.SectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SectorJpaService {
    @Autowired
    SectorRepository sectorRepository;

    public List<Sector> getAllSectors() {
        return sectorRepository.findAll();
    }
}
