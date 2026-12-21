package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.KitchenInboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.UUID;

public interface KitchenInboxRepository extends JpaRepository<KitchenInboxEntity, UUID> {

}
