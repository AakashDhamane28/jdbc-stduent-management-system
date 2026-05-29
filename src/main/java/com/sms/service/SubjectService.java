package com.sms.service;

import com.sms.dto.SubjectRequest;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Subject;
import com.sms.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubjectService {

    private final SubjectRepository subjectRepo;

    public Subject createSubject(SubjectRequest req) {
        if (subjectRepo.existsByCode(req.getCode()))
            throw new DuplicateResourceException("Subject code already exists: " + req.getCode());

        return subjectRepo.save(Subject.builder()
                .name(req.getName())
                .code(req.getCode())
                .maxMarks(req.getMaxMarks() != null ? req.getMaxMarks() : 100)
                .passingMarks(req.getPassingMarks() != null ? req.getPassingMarks() : 40)
                .description(req.getDescription())
                .build());
    }

    @Transactional(readOnly = true)
    public List<Subject> getAllSubjects() { return subjectRepo.findAll(); }

    @Transactional(readOnly = true)
    public Subject getById(Long id) {
        return subjectRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + id));
    }

    public Subject updateSubject(Long id, SubjectRequest req) {
        Subject sub = getById(id);
        sub.setName(req.getName());
        sub.setCode(req.getCode());
        if (req.getMaxMarks() != null) sub.setMaxMarks(req.getMaxMarks());
        if (req.getPassingMarks() != null) sub.setPassingMarks(req.getPassingMarks());
        sub.setDescription(req.getDescription());
        return subjectRepo.save(sub);
    }

    public void deleteSubject(Long id) {
        Subject sub = getById(id);
        subjectRepo.delete(sub);
    }
}