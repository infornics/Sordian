package com.infornics.sordian.modules.github.services;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infornics.sordian.modules.github.repositories.WebhookDeliveryRepository;
import com.infornics.sordian.modules.github.services.WebhookDispatcherService.DispatchResult;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({WebhookDispatcherService.class, ObjectMapper.class})
class WebhookDispatcherServiceTest {

    @Autowired
    private WebhookDispatcherService dispatcherService;

    @Autowired
    private WebhookDeliveryRepository deliveryRepository;

    @Test
    void dispatch_recordsDeliveryAndIgnoresDuplicates() {
        byte[] payload = "{\"action\":\"synchronize\"}".getBytes(StandardCharsets.UTF_8);

        DispatchResult first = dispatcherService.dispatch("guid-1", "pull_request", payload);
        DispatchResult second = dispatcherService.dispatch("guid-1", "pull_request", payload);

        assertThat(first).isEqualTo(DispatchResult.PROCESSED);
        assertThat(second).isEqualTo(DispatchResult.DUPLICATE);
        assertThat(deliveryRepository.existsByDeliveryId("guid-1")).isTrue();
        assertThat(deliveryRepository.count()).isEqualTo(1);
    }

    @Test
    void dispatch_handlesInstallationAndReviewEvents() {
        DispatchResult install = dispatcherService.dispatch(
                "guid-2", "installation", "{\"action\":\"created\"}".getBytes(StandardCharsets.UTF_8));
        DispatchResult review = dispatcherService.dispatch(
                "guid-3", "pull_request_review", "{\"action\":\"submitted\"}".getBytes(StandardCharsets.UTF_8));

        assertThat(install).isEqualTo(DispatchResult.PROCESSED);
        assertThat(review).isEqualTo(DispatchResult.PROCESSED);
        assertThat(deliveryRepository.count()).isEqualTo(2);
    }
}
