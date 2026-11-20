package io.sherdor.clinicmanagementsystem.service;

import io.sherdor.clinicmanagementsystem.dto.DoctorDTO;
import io.sherdor.clinicmanagementsystem.dto.request.CreateDoctorRequest;
import io.sherdor.clinicmanagementsystem.entity.AppUser;
import io.sherdor.clinicmanagementsystem.enums.Role;
import io.sherdor.clinicmanagementsystem.exception.ResourceNotFoundException;
import io.sherdor.clinicmanagementsystem.repository.AppUserRepository;
import io.sherdor.clinicmanagementsystem.repository.DoctorRepository;
import io.sherdor.clinicmanagementsystem.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public List<DoctorDTO> findAll() {

        return doctorRepository.findAll()
                .stream()
                .map(DoctorDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public DoctorDTO findById(Long id) {
        var doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id:" + id));
        return DoctorDTO.fromEntity(doctor);
    }


    public DoctorDTO create (CreateDoctorRequest request){
        if (doctorRepository.existsByEmailIgnoreCase(request.getEmail())
            || appUserRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new IllegalStateException("An account or doctor with this email already exists");
        }
        var specialty = specialtyRepository.findById(request.getSpecialtyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Specialty not found with id: " + request.getSpecialtyId()
                ));

        var doctor = request.toEntity(specialty);
        var savedDoctor = doctorRepository.save(doctor);
        var appUser = AppUser.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.DOCTOR)
                .doctor(savedDoctor)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        appUserRepository.save(appUser);
        return DoctorDTO.fromEntity(savedDoctor);
    }

    public void deleteById(Long id) {

        if (!doctorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }
        doctorRepository.deleteById(id);
    }

    public List<DoctorDTO> findByLastName(String lastName){
        var doctors = doctorRepository.findByLastNameContainingIgnoreCase(lastName);
        if (doctors.isEmpty()){
            throw new ResourceNotFoundException("No doctors found with last name containing: " + lastName);
        }

        return doctors
                .stream()
                .map(DoctorDTO::fromEntity)
                .toList();
    }

    public List<DoctorDTO> findBySpecialtyId(Long id){
        var specialty = doctorRepository.findBySpecialtyId(id);
        if (specialty.isEmpty()){
            throw new ResourceNotFoundException("No doctors found with specialty id: " + id);
        }
        return specialty
                .stream()
                .map(DoctorDTO::fromEntity)
                .toList();
    }

    public DoctorDTO findChiefDoctor() {
        var doctor = doctorRepository.findChiefDoctor()
                .orElseThrow(() ->
                        new ResourceNotFoundException("Chief doctor not found"));

        return DoctorDTO.fromEntity(doctor);
    }
}