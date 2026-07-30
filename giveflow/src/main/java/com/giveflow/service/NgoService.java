package com.giveflow.service;

import com.giveflow.dto.response.NgoResponse;
import com.giveflow.entity.Ngo;
import com.giveflow.exception.ResourceNotFoundException;
import com.giveflow.repository.NgoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NgoService {

    private final NgoRepository ngoRepository;

    public List<NgoResponse> search(String search) {
        return ngoRepository.search(search).stream()
                .map(NgoResponse::fromEntity)
                .toList();
    }

    public NgoResponse getById(Long id) {
        return NgoResponse.fromEntity(findOrThrow(id));
    }

    /** Package-visible helper for DonationService to attach the entity to a new Donation. */
    Ngo findOrThrow(Long id) {
        return ngoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found: " + id));
    }
}
