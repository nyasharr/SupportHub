package com.caseapp.controller;

import com.caseapp.entity.PasswordRecord;
import com.caseapp.entity.User;
import com.caseapp.service.PasswordRecordService;
import com.caseapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passwords")
@RequiredArgsConstructor
public class PasswordRecordController {

    private final PasswordRecordService passwordRecordService;
    private final UserService userService;

    @PostMapping("/add")
    public ResponseEntity<PasswordRecord> createPassword(@Valid @RequestBody PasswordRecord request,
                                                         Authentication authentication) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);
        request.setCreatedBy(user);
        request.setUpdatedBy(user);
        PasswordRecord created = passwordRecordService.create(request);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/get")
    public ResponseEntity<List<PasswordRecord>> getAllPasswords() {
        return ResponseEntity.ok(passwordRecordService.getAll());
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<PasswordRecord> getPassword(@PathVariable Long id) {
        return ResponseEntity.ok(passwordRecordService.getById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<PasswordRecord> updatePassword(@PathVariable Long id,
                                                         @Valid @RequestBody PasswordRecord request,
                                                         Authentication authentication) {
        PasswordRecord existing = passwordRecordService.getById(id);
        existing.setServer(request.getServer());
        existing.setUsername(request.getUsername());
        existing.setPassword(request.getPassword());
        existing.setHostname(request.getHostname());

        String email = authentication.getName();
        User user = userService.getUserByEmail(email);
        existing.setUpdatedBy(user);

        PasswordRecord updated = passwordRecordService.update(existing);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deletePassword(@PathVariable Long id) {
        passwordRecordService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

