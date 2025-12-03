package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.data.UserData;
import com.gym.spring_core.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock
    private TraineeDAO traineeDAO;

    @Mock
    private NumberGenerator numberGenerator;

    @Mock
    private UsernameGenerator usernameGenerator;

    @InjectMocks
    private TraineeService traineeService;

    @BeforeEach
    void setUp() {
        traineeService.setNumberGenerator(numberGenerator);
        traineeService.setUsernameGenerator(usernameGenerator);
    }

    @Test
    void testCreateTrainee() {
        when(numberGenerator.generateId()).thenReturn(1L);
        when(numberGenerator.generatePassword()).thenReturn("pass123");
        when(usernameGenerator.calculateUsername(
                anyLong(),
                eq("John"),
                eq("Doe")
        )).thenReturn("John.Doe");

        TraineeData dto = new TraineeData(
                new UserData(
                        null,
                        "John",
                        "Doe",
                        true
                ),
                LocalDate.of(1990, 1, 1),
                "123 Street"
        );

        Long id = traineeService.createTrainee(dto);

        assertEquals(1L, id);

        ArgumentCaptor<Trainee> captor = ArgumentCaptor.forClass(Trainee.class);
        verify(traineeDAO).addTrainee(captor.capture());

        Trainee saved = captor.getValue();
        assertEquals("John.Doe", saved.getUsername());
        assertEquals("pass123", saved.getPassword());
        assertEquals("123 Street", saved.getAddress());

        assertTrue(saved.isActive());
    }

    @Test
    void testUpdateTrainee() {
        when(usernameGenerator.calculateUsername(
                eq(1L),
                eq("Johnny"),
                eq("Doe")
        )).thenReturn("Johnny.Doe");

        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setFirstName("John");
        existing.setLastName("Doe");
        existing.setUsername("John.Doe");
        existing.setActive(true);
        System.out.println(existing.getUsername());

        when(traineeDAO.getTrainee(id)).thenReturn(Optional.of(existing));

        TraineeData dto = new TraineeData(
                new UserData(
                        null,
                        "Johnny",
                        "Doe",
                        false
                ),
                LocalDate.of(1990, 1, 1),
                "456 Ave"
        );

        doAnswer(invocation -> {
            String username = invocation.getArgument(1);
            TraineeData data = invocation.getArgument(2);

            existing.setFirstName(data.userData().firstName());
            existing.setLastName(data.userData().lastName());
            existing.setAddress(data.address());
            existing.setActive(data.userData().isActive());
            existing.setUsername(username);

            return null;
        }).when(traineeDAO).updateTrainee(1L, "Johnny.Doe", dto);

        traineeService.updateTrainee(id, dto);

        assertEquals(1L, existing.getUserId());
        assertEquals("Johnny", existing.getFirstName());
        assertEquals("Doe", existing.getLastName());
        assertEquals("Johnny.Doe", existing.getUsername());
        assertEquals("456 Ave", existing.getAddress());
        assertFalse(existing.isActive());

        verify(traineeDAO).updateTrainee(1L, "Johnny.Doe", dto);
    }

    @Test
    void testDeleteTrainee() {
        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setUsername("John.Doe");

        when(traineeDAO.getTrainee(id)).thenReturn(Optional.of(existing));
        when(traineeDAO.removeTrainee(id)).thenReturn(existing);

        Optional<String> username = traineeService.deleteTrainee(id);

        assertTrue(username.isPresent());
        assertEquals("John.Doe", username.get());
        verify(traineeDAO).removeTrainee(id);
    }

    @Test
    void testGetUsername() {
        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setUsername("John.Doe");

        when(traineeDAO.getTrainee(id)).thenReturn(Optional.of(existing));

        Optional<String> username = traineeService.getUsername(id);

        assertTrue(username.isPresent());
        assertEquals("John.Doe", username.get());
    }
}

