package com.mitia.web;

import com.mitia.domain.Telos;
import com.mitia.domain.TelosHorizon;
import com.mitia.domain.TelosStatus;
import com.mitia.repository.TelosRepository;
import com.mitia.web.dto.TelosDto;
import com.mitia.web.dto.TelosRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/telos")
public class TelosController {

    private final TelosRepository telosRepository;

    public TelosController(TelosRepository telosRepository) {
        this.telosRepository = telosRepository;
    }

    @GetMapping
    public List<TelosDto> list() {
        return telosRepository.findAllByOrderByCreatedAtDesc().stream().map(TelosDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TelosDto create(@Valid @RequestBody TelosRequest request) {
        Telos telos = new Telos();
        applyRequest(telos, request);
        return TelosDto.from(telosRepository.save(telos));
    }

    @PutMapping("/{id}")
    public TelosDto update(@PathVariable Long id, @Valid @RequestBody TelosRequest request) {
        Telos telos = telosRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Telos not found"));
        applyRequest(telos, request);
        return TelosDto.from(telosRepository.save(telos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!telosRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Telos not found");
        }
        telosRepository.deleteById(id);
    }

    private void applyRequest(Telos telos, TelosRequest request) {
        telos.setTitle(request.title());
        telos.setDescription(request.description());
        telos.setHorizon(request.horizon() == null ? TelosHorizon.SHORT : request.horizon());
        telos.setStatus(request.status() == null ? TelosStatus.ACTIVE : request.status());
    }
}
