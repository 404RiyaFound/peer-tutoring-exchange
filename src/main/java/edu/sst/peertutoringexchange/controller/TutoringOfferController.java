package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService service;

    public TutoringOfferController(TutoringOfferService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoringOfferResponse create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<TutoringOfferResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(@PathVariable("id") Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(@PathVariable("id") Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<TutoringOfferResponse> searchByTag(@RequestParam("tag") String tag) {
        return service.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<TutoringOfferResponse> findByOwnerId(@PathVariable("ownerId") Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}