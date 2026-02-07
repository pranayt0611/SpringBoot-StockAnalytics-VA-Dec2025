package io.endeavour.stocks.service;

import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.entity.stocks.SubSector;
import io.endeavour.stocks.repository.stocks.SubSectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubSectorJpaService {
    @Autowired
    SubSectorRepository subSectorRepository;


    public List<SubSector> getAllSubSectors() {
        return subSectorRepository.findAll();
    }
}
