package com.example.demo.service;

import com.example.demo.dto.BinRequest;
import com.example.demo.dto.BinResponse;
import com.example.demo.entity.Bin;
import com.example.demo.entity.Zone;
import com.example.demo.repository.BinRepository;
import com.example.demo.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BinService {

    private final BinRepository binRepo;
    private final ZoneRepository zoneRepo;

    public BinService(BinRepository binRepo, ZoneRepository zoneRepo) {
        this.binRepo = binRepo;
        this.zoneRepo = zoneRepo;
    }

    public List<BinResponse> findAll() {
        return binRepo.findAll().stream().map(this::toResponse).toList();
    }

    public BinResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public BinResponse create(BinRequest req) {
        if (binRepo.existsByBinCode(req.binCode)) {
            throw new IllegalArgumentException("bin_code already exists");
        }

        Bin b = new Bin();
        apply(b, req, true);
        return toResponse(binRepo.save(b));
    }

    @Transactional
    public BinResponse update(Long id, BinRequest req) {
        Bin b = getOrThrow(id);
        apply(b, req, false);
        return toResponse(binRepo.save(b));
    }

    @Transactional
    public void delete(Long id) {
        if (!binRepo.existsById(id)) throw new IllegalArgumentException("bin not found");
        binRepo.deleteById(id);
    }

    private void apply(Bin b, BinRequest req, boolean isCreate) {
        if (isCreate || req.binCode != null) b.setBinCode(req.binCode);
        if (isCreate || req.type != null) b.setType(Bin.BinType.valueOf(req.type));

        if (req.zoneId == null) {
            b.setZone(null);
        } else {
            Zone z = zoneRepo.findById(req.zoneId)
                    .orElseThrow(() -> new IllegalArgumentException("zone not found"));
            b.setZone(z);
        }

        if (isCreate || req.lat != null) b.setLat(req.lat);
        if (isCreate || req.lng != null) b.setLng(req.lng);

        if (isCreate || req.installationDate != null) {
        	   b.setInstallationDate(req.installationDate);
        	}

        if (req.isActive != null) b.setIsActive(req.isActive);
        if (req.notes != null) b.setNotes(req.notes);
    }

    private Bin getOrThrow(Long id) {
        return binRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("bin not found"));
    }

    private BinResponse toResponse(Bin b) {
        BinResponse r = new BinResponse();
        r.id = b.getId();
        r.binCode = b.getBinCode();
        r.type = b.getType().name();
        r.zoneId = (b.getZone() != null) ? b.getZone().getId() : null;
        r.lat = b.getLat();
        r.lng = b.getLng();
        r.installationDate = b.getInstallationDate();
        r.isActive = b.getIsActive();
        r.notes = b.getNotes();
        r.createdAt = b.getCreatedAt();
        r.updatedAt = b.getUpdatedAt();
        return r;
    }
}