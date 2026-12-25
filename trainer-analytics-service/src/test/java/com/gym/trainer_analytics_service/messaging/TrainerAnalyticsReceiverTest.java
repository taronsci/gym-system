package com.gym.trainer_analytics_service.messaging;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.trainer_analytics_service.service.TrainerAnalyticsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;

import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public class TrainerAnalyticsReceiverTest {
    @Mock
    private TrainerAnalyticsService trainerAnalyticsService;

    @InjectMocks
    private TrainerAnalyticsReceiver receiver;

    @Test
    void testReceiveAddMessageSuccess() {
        TrainerHoursAddRequest addRequest = new TrainerHoursAddRequest(
                "John.Doe",
                "John",
                "Doe",
                true,
                LocalDateTime.of(2026, 12, 30, 13, 1),
                60
        );
        Message<TrainerHoursAddRequest> message = mock(Message.class);
        when(message.getPayload()).thenReturn(addRequest);

        receiver.receiveMessage(message);

        verify(trainerAnalyticsService, times(1)).addTrainerSummary(addRequest);
    }

    @Test
    void testReceiveDeleteMessageSuccess() {
        TrainerHoursDeleteRequest deleteRequest = new TrainerHoursDeleteRequest(
                "John.Doe",
                LocalDateTime.of(2026, 12, 30, 13, 1),
                90
        );
        Message<TrainerHoursDeleteRequest> message = mock(Message.class);
        when(message.getPayload()).thenReturn(deleteRequest);

        receiver.receiveMessage(message);

        verify(trainerAnalyticsService, times(1)).deleteTrainerSummary(deleteRequest);
    }

    @Test
    void testReceiveDeleteMessageIllegalStateException() {
        TrainerHoursDeleteRequest deleteRequest = new TrainerHoursDeleteRequest(
                "John.Doe",
                LocalDateTime.of(2026, 12, 30, 13, 1),
                90
        );
        Message<TrainerHoursDeleteRequest> message = mock(Message.class);
        when(message.getPayload()).thenReturn(deleteRequest);
        doThrow(new IllegalStateException("Test exception"))
                .when(trainerAnalyticsService).deleteTrainerSummary(deleteRequest);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            receiver.receiveMessage(message);
        });

        assertEquals("Test exception", exception.getMessage());
        verify(trainerAnalyticsService, times(1)).deleteTrainerSummary(deleteRequest);
    }

}
