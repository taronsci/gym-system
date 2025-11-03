package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dto.TraineeDTO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
        traineeDAO = mock(TraineeDAO.class);
        numberGenerator = mock(NumberGenerator.class);
        usernameGenerator = mock(UsernameGenerator.class);

        traineeService = new TraineeService(traineeDAO);
        traineeService.setNumberGenerator(numberGenerator);
        traineeService.setUsernameGenerator(usernameGenerator);

        when(numberGenerator.generateId()).thenReturn(1L, 2L);
        when(numberGenerator.generatePassword()).thenReturn("pass123");

        when(usernameGenerator.calculateUsername(
                any(),
                eq("John"),
                eq("Doe"),
                any(),
                any(),
                any()
        )).thenReturn("John.Doe");
        when(usernameGenerator.calculateUsername(
                any(),
                eq("Johnny"),
                eq("Doe"),
                any(),
                any(),
                any()
        )).thenReturn("Johnny.Doe");
    }

    @Test
    void testCreateTrainee() {
        TraineeDTO dto = new TraineeDTO(
            new UserDTO(
                1L,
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
        Long id = 1L;
        Trainee existing = new Trainee();
        existing.setUserId(id);
        existing.setFirstName("John");
        existing.setLastName("Doe");
        existing.setUsername("John.Doe");
        existing.setActive(true);
        System.out.println(existing.getUsername());

        when(traineeDAO.getTrainee(id)).thenReturn(Optional.of(existing));

        TraineeDTO dto = new TraineeDTO(
            new UserDTO(
                null,
                "Johnny",
                null,
                false
            ),
            LocalDate.of(1990, 1, 1),
            "456 Ave"
        );

        assertTrue(traineeService.updateTrainee(id, dto));

        assertEquals(1L, existing.getUserId());
        assertEquals("Johnny", existing.getFirstName());
        assertEquals("Doe", existing.getLastName());
        assertEquals("Johnny.Doe", existing.getUsername());
        assertEquals("456 Ave", existing.getAddress());
        assertFalse(existing.isActive());

        verify(traineeDAO).updateTrainee(id, existing);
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

    @Test
    void testUsernameGenerator_uniqueUsername() {
        Map<Long, Trainee> existing = new HashMap<>();
        Trainee t = new Trainee();
        t.setUsername("John.Doe");
        t.setUserId(1L);
        existing.put(1L, t);

        UsernameGenerator generator = new UsernameGenerator();
        String username = generator.calculateUsername(2L, "John", "Doe", existing::values,
                Trainee::getUserId, Trainee::getUsername);

        assertEquals("John.Doe1", username);
    }
}

