package edu.sst.peertutoringexchange.service;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;

@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository offers;
    private final TutorProfileRepository profiles;

    public TutoringOfferService(TutoringOfferRepository offers, TutorProfileRepository profiles) {
        this.offers = offers;
        this.profiles = profiles;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer offer = new TutoringOffer();
        offer.setOwner(getOwner(request.tutorId()));
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTags(clean(request.tags()));
        return toResponse(offers.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return offers.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(get(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = get(id);
        offer.setOwner(getOwner(request.tutorId()));
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTags(clean(request.tags()));
        return toResponse(offer);
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = get(id);
        if (request.tutorId() != null)
            offer.setOwner(getOwner(request.tutorId()));
        if (request.title() != null)
            offer.setTitle(request.title().trim());
        if (request.description() != null)
            offer.setDescription(request.description().trim());
        if (request.tags() != null)
            offer.setTags(clean(request.tags()));
        return toResponse(offer);
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        return offers.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId); // 404 for an unknown owner
        return offers.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private TutoringOffer get(Long id) {
        return offers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private TutorProfile getOwner(Long id) {
        return profiles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner profile not found"));
    }

    private Set<String> clean(Set<String> tags) {
        return tags.stream().map(String::trim).collect(Collectors.toSet());
    }

    private TutoringOfferResponse toResponse(TutoringOffer o) {
        return new TutoringOfferResponse(o.getId(), o.getTitle(), o.getDescription(),
                new TreeSet<>(o.getTags()), o.getOwner().getId());
    }
}