package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final TutorProfileService service;

    public TutorProfileController(TutorProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<TutorProfileResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(@PathVariable("id") Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(@PathVariable("id") Long id,
            @Valid @RequestBody TutorProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<TutorProfileResponse> searchByTag(@RequestParam("tag") String tag) {
        return service.searchByTag(tag);
    }
}