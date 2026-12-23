package edu.sst.peertutoringexchange.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;

@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository profiles;

    public TutorProfileService(TutorProfileRepository profiles) {
        this.profiles = profiles;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        setEmail(profile, request.email());
        profile.setBio(request.bio().trim());
        profile.setTags(clean(request.tags()));
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return profiles.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(get(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = get(id);
        setEmail(profile, request.email());
        profile.setName(request.name().trim());
        profile.setBio(request.bio().trim());
        profile.setTags(clean(request.tags()));
        return save(profile);
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = get(id);
        if (request.email() != null)
            setEmail(profile, request.email());
        if (request.name() != null)
            profile.setName(request.name().trim());
        if (request.bio() != null)
            profile.setBio(request.bio().trim());
        if (request.tags() != null)
            profile.setTags(clean(request.tags()));
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        return profiles.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private TutorProfile get(Long id) {
        return profiles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private void setEmail(TutorProfile profile, String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        profiles.findByEmailIgnoreCase(normalized)
                .filter(other -> !other.getId().equals(profile.getId()))
                .ifPresent(other -> {
                    throw conflict();
                });
        profile.setEmail(normalized);
    }

    private TutorProfileResponse save(TutorProfile profile) {
        try {
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException e) {
            // two requests used the same email at the same moment
            throw conflict();
        }
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
    }

    private Set<String> clean(Set<String> tags) {
        return tags.stream().map(String::trim).collect(Collectors.toSet());
    }

    private TutorProfileResponse toResponse(TutorProfile p) {
        return new TutorProfileResponse(p.getId(), p.getName(), p.getEmail(),
                p.getBio(), new TreeSet<>(p.getTags()));
    }
}