package io.sherdor.clinicmanagementsystem.service;

import io.sherdor.clinicmanagementsystem.dto.DoctorDTO;
import io.sherdor.clinicmanagementsystem.dto.request.CreateDoctorRequest;
import io.sherdor.clinicmanagementsystem.entity.AppUser;
import io.sherdor.clinicmanagementsystem.entity.Doctor;
import io.sherdor.clinicmanagementsystem.entity.Specialty;
import io.sherdor.clinicmanagementsystem.enums.Role;
import io.sherdor.clinicmanagementsystem.repository.AppUserRepository;
import io.sherdor.clinicmanagementsystem.repository.DoctorRepository;
import io.sherdor.clinicmanagementsystem.repository.SpecialtyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DoctorServiceTest {
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private SpecialtyRepository specialtyRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private DoctorService doctorService;
    @Mock
    private Specialty specialty = mock(Specialty.class);

    CreateDoctorRequest request;

    private CreateDoctorRequest createValidRequest() {
        return CreateDoctorRequest.builder()
                .firstName("John")
                .lastName("Smith")
                .email("john.smith@clinic.com")
                .phone("+123456789")
                .officeRoom("101")
                .specialtyId(1L)
                .password("StrongPassword123")
                .build();
    }

    @BeforeEach
    void setUp(){
        request = createValidRequest();
        when(doctorRepository.existsByEmailIgnoreCase(request.getEmail())).thenReturn(false);
        when(appUserRepository.existsByEmailIgnoreCase(request.getEmail())).thenReturn(false);
        when(specialtyRepository.findById(1L)).thenReturn(Optional.of(specialty));
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocationOnMock -> {
            Doctor doctor = invocationOnMock.getArgument(0);
            doctor.setId(10L);
            return doctor;
        });
        when(specialty.getId()).thenReturn(1L);
        when(specialty.getName()).thenReturn("Cardiology");
    }

    @Test
    void create_ShouldCreateDoctorAndAppUser_WhenRequestIsValid() {
        DoctorDTO result = doctorService.create(request);
        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("john.smith@clinic.com", result.getEmail());
        assertEquals(1L, result.getSpecialtyId());
        assertEquals("Cardiology", result.getSpecialtyName());

        ArgumentCaptor<Doctor> doctorCaptor =
                ArgumentCaptor.forClass(Doctor.class);

        verify(doctorRepository).save(doctorCaptor.capture());

        Doctor savedDoctor = doctorCaptor.getValue();

        assertEquals("John", savedDoctor.getFirstName());
        assertEquals("Smith", savedDoctor.getLastName());
        assertEquals("john.smith@clinic.com", savedDoctor.getEmail());
        assertSame(specialty, savedDoctor.getSpecialty());

        ArgumentCaptor<AppUser> appUserCaptor =
                ArgumentCaptor.forClass(AppUser.class);

        verify(appUserRepository).save(appUserCaptor.capture());

        AppUser savedAppUser = appUserCaptor.getValue();

        assertEquals("john.smith@clinic.com", savedAppUser.getEmail());
        assertEquals("encoded-password", savedAppUser.getPasswordHash());
        assertEquals(Role.DOCTOR, savedAppUser.getRole());
        assertSame(savedDoctor, savedAppUser.getDoctor());

        verify(passwordEncoder).encode(request.getPassword());
    }
}
