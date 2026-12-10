
package com.agron.service;

import com.agron.entity.AgricultureExpert;
import com.agron.repository.AgricultureExpertRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AgricultureExpertService {

    @Autowired
    private AgricultureExpertRepository expertRepository;

    // Add New Agriculture Expert
    public AgricultureExpert addExpert(AgricultureExpert expert) {

        if (expertRepository.existsByEmail(expert.getEmail())) {
            throw new RuntimeException("Expert email already exists!");
        }

        expert.setAvailable(true);

        return expertRepository.save(expert);
    }

    // Get All Agriculture Experts
    @Transactional(readOnly = true)
    public List<AgricultureExpert> getAllExperts() {

        return expertRepository.findAll();
    }

    // Get Expert By ID
    @Transactional(readOnly = true)
    public AgricultureExpert getExpertById(Long id) {

        return expertRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Agriculture expert not found with ID: " + id
                        )
                );
    }

    // Find Expert By Email
    @Transactional(readOnly = true)
    public AgricultureExpert getExpertByEmail(String email) {

        return expertRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Agriculture expert not found!")
                );
    }

    // Search Experts By Specialization
    @Transactional(readOnly = true)
    public List<AgricultureExpert> searchBySpecialization(
            String specialization) {

        return expertRepository
                .findBySpecializationContainingIgnoreCase(specialization);
    }

    // Get Available Experts
    @Transactional(readOnly = true)
    public List<AgricultureExpert> getAvailableExperts() {

        return expertRepository.findByAvailableTrue();
    }

    // Find Experts By Location
    @Transactional(readOnly = true)
    public List<AgricultureExpert> getExpertsByLocation(String location) {

        return expertRepository
                .findByLocationContainingIgnoreCase(location);
    }

    // Find Experts By Consultation Mode
    @Transactional(readOnly = true)
    public List<AgricultureExpert> getExpertsByConsultationMode(
            String consultationMode) {

        return expertRepository
                .findByConsultationModeIgnoreCase(consultationMode);
    }

    // Update Expert Details
    public AgricultureExpert updateExpert(
            Long id,
            AgricultureExpert updatedExpert) {

        AgricultureExpert expert = getExpertById(id);

        expert.setFullName(updatedExpert.getFullName());
        expert.setEmail(updatedExpert.getEmail());
        expert.setMobile(updatedExpert.getMobile());
        expert.setSpecialization(updatedExpert.getSpecialization());
        expert.setQualification(updatedExpert.getQualification());
        expert.setExperience(updatedExpert.getExperience());
        expert.setExperienceYears(updatedExpert.getExperienceYears());
        expert.setProfileImage(updatedExpert.getProfileImage());
        expert.setLocation(updatedExpert.getLocation());
        expert.setDescription(updatedExpert.getDescription());
        expert.setConsultationMode(updatedExpert.getConsultationMode());
        expert.setAvailable(updatedExpert.isAvailable());

        return expertRepository.save(expert);
    }

    // Delete Expert
    public void deleteExpert(Long id) {

        AgricultureExpert expert = getExpertById(id);

        expertRepository.delete(expert);
    }

    // Change Expert Availability
    public AgricultureExpert toggleAvailability(Long id) {

        AgricultureExpert expert = getExpertById(id);

        expert.setAvailable(!expert.isAvailable());

        return expertRepository.save(expert);
    }

    // Count Total Experts
    @Transactional(readOnly = true)
    public long getTotalExperts() {

        return expertRepository.count();
    }

    // Count Available Experts
    @Transactional(readOnly = true)
    public long getAvailableExpertCount() {

        return expertRepository.findByAvailableTrue().size();
    }
}
