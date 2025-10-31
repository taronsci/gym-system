package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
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

    @InjectMocks
    private TraineeService traineeService;

    @BeforeEach
    void setUp() {
        traineeDAO = mock(TraineeDAO.class);
        numberGenerator = mock(NumberGenerator.class);

        traineeService = new TraineeService(traineeDAO);
        traineeService.setGenerator(numberGenerator);

        when(numberGenerator.generateId()).thenReturn(1L, 2L);
        when(numberGenerator.generatePassword()).thenReturn("pass123");
    }

    @Test
    void testCreateTrainee() {
        UserDTO dto = new UserDTO(
                1L,
                "John",
                "Doe",
                true,
                LocalDate.of(1990, 1, 1),
                "123 Street",
                null,
                null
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

        when(traineeDAO.getTrainee(id)).thenReturn(Optional.of(existing));

        UserDTO dto = new UserDTO(
                null,
                "Johnny",
                null,
                false,
                LocalDate.of(1990, 1, 1),
                "456 Ave",
                null,
                null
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
    void createTrainee_ShouldGenerateUniqueUsernames() {
        Map<Long, Trainee> testStorage = new HashMap<>();

        when(traineeDAO.getAllTrainees()).thenAnswer(invocation -> new HashMap<>(testStorage));

        doAnswer(invocation -> {
            Trainee t = invocation.getArgument(0);
            testStorage.put(t.getUserId(), t);
            return null;
        }).when(traineeDAO).addTrainee(any(Trainee.class));

        UserDTO dto1 = new UserDTO(
                null,
                "John",
                "Doe",
                true,
                LocalDate.of(1990, 1, 1),
                "123 Street",
                null,
                null);
        Long id1 = traineeService.createTrainee(dto1);
        assertEquals(1L, id1);

        UserDTO dto2 = new UserDTO(null,
                "John",
                "Doe",
                true,
                LocalDate.of(1990, 1, 1),
                "123 Street",
                null,
                null);
        Long id2 = traineeService.createTrainee(dto2);
        assertEquals(2L, id2);

        Trainee first = testStorage.get(1L);
        Trainee second = testStorage.get(2L);

        assertEquals("John.Doe", first.getUsername());
        assertEquals("John.Doe1", second.getUsername());
    }

}

