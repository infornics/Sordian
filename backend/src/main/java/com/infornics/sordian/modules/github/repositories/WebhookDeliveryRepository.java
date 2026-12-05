package com.infornics.sordian.modules.github.repositories;

import com.infornics.sordian.modules.github.models.WebhookDelivery;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, UUID> {

    boolean existsByDeliveryId(String deliveryId);
}
